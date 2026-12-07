package com.sh.aicommerce.search.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.sh.aicommerce.brand.es.BrandDocument;
import com.sh.aicommerce.common.exception.search.SearchException;
import com.sh.aicommerce.product.es.repository.ProductDocumentRepository;
import com.sh.aicommerce.behavior.dto.BehaviorEventRequestDto;
import com.sh.aicommerce.redis.behavior.BehaviorEvent;
import com.sh.aicommerce.redis.search.SearchRanking;
import com.sh.aicommerce.search.dto.BrandAutoCompletionDto;
import com.sh.aicommerce.search.dto.RankingDto;
import com.sh.aicommerce.search.dto.SearchResultProductDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {
    private final ElasticsearchClient elasticsearchClient;
    private final ProductDocumentRepository productDocumentRepository;
    private final SearchRanking searchRanking;
    private final BehaviorEvent behaviorEvent;


    // 검색 -> 모든 상품 조회
    public List<SearchResultProductDto> search(Long memberId, Long lastId, String keyword, String sort, List<Object> searchAfter) {

        // 로그인한 회원이 검색어 입력시 -> 행동 이벤트 Redis에 저장
        if (memberId != null && lastId == null)
            behaviorEvent.setBehaviorEvent(BehaviorEventRequestDto.searchBehaviorEvent(memberId, keyword));

        if (keyword == null || keyword.isBlank()) {
            //! 여기에는 키워드에 대한 값 없이 검색 할 때 어떤 값이 추출하도록 할지 설정
            return List.of();
        }

        // Keyword에 대한 값 빈 값 제거
        keyword = keyword.trim();
        //인기 검색어 저장
        searchRanking.saveKeyword(keyword);

        // 인기 검색어 저장
        List<SearchResultProductDto> results = productDocumentRepository.search(keyword, sort, searchAfter);
        log.info("[상품 검색] 검색어 : {} , 검색 결과 : {}", keyword, results.size());
        return results;
    }

    /**
     * elasticSearchClient : ElasticSearch 서버에 검색을 요청을 보내고 결과 값을 받아옴
     * suggest : 자동 요청 설정 구성
     * suggests : 자동 요청 설정에 구성에 필요한 구성품
     */
    public List<BrandAutoCompletionDto> productAutoCompletion(String prefix){

        if(prefix == null || prefix.isBlank()) return List.of();

        try {
            SearchResponse<BrandDocument> response = elasticsearchClient.search(searchRequest -> searchRequest
                            .index("brands") // "brands" Index에서 검색
                            .suggest(suggestBuilder -> suggestBuilder // suggest : 자동 완성 구성 요청
                                    // brand_suggest에 대한 값은 ES 안에 필드 값이 아닌 자동완성 요청 결과의 이름
                                    // KEY : "brand_suggest" -> Value : 자동 완성 결과 return 값
                                    .suggesters("brand_suggest", su -> su
                                            .prefix(prefix)
                                            .completion(c -> c
                                                    .field("suggest")
                                                    .size(5))
                                    )
                            ),
                    BrandDocument.class
            );

            return response.suggest()
                    .get("brand_suggest")
                    .stream()
                    .flatMap(s -> s.completion().options().stream())
                    .map(option -> new BrandAutoCompletionDto(option.source()))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            log.error("[브랜드 자동 완성 실패] prefix : {}", prefix, e);
            throw new SearchException("브랜드 검색 시 오류가 발생했습니다.");
        }
    }

    public List<RankingDto> getRankingList() {
        return searchRanking.getKeywordRanking();
    }
}