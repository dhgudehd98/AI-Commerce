package com.sh.aicommerce.product.crawling;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.ScriptTimeoutException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

@Slf4j
public final class KreamCatalogCrawler {
    static final int DEFAULT_LIMIT = 5;
    private static final int MAX_SCROLLS = 100;
    private static final int MAX_SCROLLS_WITHOUT_RESULTS = 5;
    private static final Duration PAGE_TIMEOUT = Duration.ofSeconds(30);
    private static final Duration INITIAL_RENDER_DELAY = Duration.ofSeconds(5);
    private static final Duration SCROLL_SETTLE_DELAY = Duration.ofSeconds(2);
    private static final Path OUTPUT_DIRECTORY = Path.of("build", "kream-catalog");
    private static final String USER_AGENT =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36";
    private static final String CARD_SELECTOR = "a.product_card[href^='/products/']";
    private static final By PRODUCT_CARD = By.cssSelector(CARD_SELECTOR);
    private static final List<Category> CATEGORIES = List.of(
            new Category("outer", "https://kream.co.kr/categories/49/22"),
            new Category("shoes", "https://kream.co.kr/search?keyword=%EB%9F%AC%EB%8B%9D%ED%99%94&tab=products"),
            new Category("bottoms", "https://kream.co.kr/categories/51")
    );
    private static final List<Category> SUBCATEGORIES = List.of(
            new Category("windbreaker", "https://kream.co.kr/categories/49/22"),
            new Category("short-padded-jacket", "https://kream.co.kr/categories/49/20"),
            new Category("lightweight-padded-jacket", "https://kream.co.kr/categories/49/150"),
            new Category("hoodie", "https://kream.co.kr/categories/50/23"),
            new Category("cardigan", "https://kream.co.kr/categories/50/75"),
            new Category("shirt", "https://kream.co.kr/search?tab=products&shop_category_id=190,191&keyword=%EC%85%94%EC%B8%A0&sort=recommend"),
            new Category("soccer-jersey", "https://kream.co.kr/search?keyword=%EC%9C%A0%EB%8B%88%ED%8F%BC&tab=products"),
            new Category("denim-pants", "https://kream.co.kr/categories/51/173"),
            new Category("training-pants", "https://kream.co.kr/categories/51/177"),
            new Category("sneakers", "https://kream.co.kr/categories/44/1"),
            new Category("running-shoes", "https://kream.co.kr/search?keyword=%EB%9F%AC%EB%8B%9D%ED%99%94&tab=products"),
            new Category("soccer-shoes", "https://kream.co.kr/search?keyword=%EC%B6%95%EA%B5%AC%ED%99%94&tab=products&my_size=off")
    );
    private static final String READ_CARDS = """
            const rows = [];
            for (const card of document.querySelectorAll(arguments[0])) {
                const image = card.querySelector('.thumbnail img');
                const priceNode = card.querySelector('[data-sdui-id^="product_price/"] p');
                const brand = card.querySelector('[data-sdui-id^="product_brand_name/"] p');
                const priceBox = priceNode?.closest('.price-info-container');
                const productName = priceBox?.previousElementSibling?.querySelector('p')?.textContent.trim()
                    || image?.alt.replace(/ *[(][^()]*[)] *$/, '').trim();
                const brandName = brand?.textContent.trim();
                const price = priceNode?.textContent.trim();
                const imageUrl = image?.getAttribute('src');
                if (productName && brandName && /^[0-9,]+ *원$/.test(price) && imageUrl?.startsWith('https://')) {
                    rows.push({
                        href: card.getAttribute('href'), productName, brandName,
                        price: Number(price.replace(/[^0-9]/g, '')), imageUrl
                    });
                }
            }
            return rows;
            """;

    private KreamCatalogCrawler() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        int limit = args.length == 0 ? DEFAULT_LIMIT : Integer.parseInt(args[0]);
        String categoryName = args.length > 1 ? args[1] : "";
        boolean headless = args.length < 3 || Boolean.parseBoolean(args[2]);
        crawl(limit, headless, categoryName);
    }

    static void crawl(int limit, boolean headless, String categoryName) throws IOException, InterruptedException {
        if (limit < 1) {
            throw new IllegalArgumentException("카테고리별 수집 건수는 1 이상이어야 합니다.");
        }

        List<Category> categories = categoryName.isBlank()
                ? CATEGORIES
                : java.util.stream.Stream.concat(CATEGORIES.stream(), SUBCATEGORIES.stream())
                        .filter(category -> category.fileName().equalsIgnoreCase(categoryName))
                        .toList();
        if (categories.isEmpty()) {
            throw new IllegalArgumentException("등록되지 않은 수집 카테고리입니다. category=" + categoryName);
        }

        Files.createDirectories(OUTPUT_DIRECTORY);
        var mapper = new ObjectMapper().writerWithDefaultPrettyPrinter();
        var options = new ChromeOptions().addArguments("--window-size=1440,1100");
        var logging = new LoggingPreferences();
        logging.enable(LogType.PERFORMANCE, Level.ALL);
        options.setCapability("goog:loggingPrefs", logging);

        // 자동화 감지 완화 (효과는 사이트 정책에 따라 다름)
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        options.addArguments("--user-agent=" + USER_AGENT);

        if (headless) {
            options.addArguments("--headless=new");
        }
        boolean failed = false;
        for (Category category : categories) {
            try {
                ChromeDriver driver = new ChromeDriver(options);
                try {
                    driver.manage().timeouts().pageLoadTimeout(PAGE_TIMEOUT);
                    log.info("[KREAM 상품 수집 시작] category={}, target={}", category.fileName(), limit);
                    List<ProductCard> products = collect(driver, category, limit);
                    Path output = OUTPUT_DIRECTORY.resolve(category.fileName() + ".json");
                    mapper.writeValue(output.toFile(), products);
                    log.info("[KREAM 상품 수집] category={}, count={}, target={}, file={}",
                            category.fileName(), products.size(), limit, output);
                } finally {
                    driver.quit();
                }
            } catch (WebDriverException e) {
                failed = true;
                log.error("[KREAM 상품 수집 실패] category={}, url={}", category.fileName(), category.url(), e);
            }
        }
        if (failed) {
            throw new IllegalStateException("일부 카테고리에서 상품 목록을 불러오지 못했습니다.");
        }
    }

    private static List<ProductCard> collect(ChromeDriver driver, Category category, int limit)
            throws InterruptedException {
        driver.get(category.url());
        Thread.sleep(INITIAL_RENDER_DELAY.toMillis());
        Map<String, ProductCard> products = new LinkedHashMap<>();
        try {
            new WebDriverWait(driver, PAGE_TIMEOUT).until(browser -> readCards(driver, products) > 0);
        } catch (TimeoutException e) {
            log.warn("[KREAM 상품 카드 확인] category={}, title={}, cards={}, url={}",
                    category.fileName(), driver.getTitle(),
                    driver.findElements(PRODUCT_CARD).size(), driver.getCurrentUrl());
            dumpFailure(driver, category);
            throw e;
        }
        log.info("[KREAM 상품 수집 진행] category={}, count={}, target={}",
                category.fileName(), Math.min(products.size(), limit), limit);

        int scrollsWithoutResults = 0;
        for (int scroll = 0; scroll < MAX_SCROLLS && products.size() < limit
                && scrollsWithoutResults < MAX_SCROLLS_WITHOUT_RESULTS; scroll++) {
            try {
                driver.executeScript("window.scrollTo(0, document.body.scrollHeight);");
                Thread.sleep(SCROLL_SETTLE_DELAY.toMillis());
                int added = readCards(driver, products);
                scrollsWithoutResults = added == 0 ? scrollsWithoutResults + 1 : 0;
                log.info("[KREAM 상품 수집 진행] category={}, count={}, added={}, target={}",
                        category.fileName(), Math.min(products.size(), limit), added, limit);
            } catch (TimeoutException | ScriptTimeoutException e) {
                scrollsWithoutResults++;
                log.warn("[KREAM 추가 상품 로딩 지연] category={}, count={}, consecutive={}, timeout={}",
                        category.fileName(), products.size(), scrollsWithoutResults, e.getClass().getSimpleName());
            }
        }
        logScrollState(driver, category, "after", products.size());
        logScrollRequests(driver, category);
        return products.values().stream().limit(limit).toList();
    }

    /** 실패 시점의 스크린샷과 HTML을 저장해 차단/구조 변경 여부를 확인할 수 있게 한다. */
    private static void dumpFailure(ChromeDriver driver, Category category) {
        try {
            Path png = OUTPUT_DIRECTORY.resolve(category.fileName() + "-fail.png");
            Path html = OUTPUT_DIRECTORY.resolve(category.fileName() + "-fail.html");
            Files.write(png, driver.getScreenshotAs(OutputType.BYTES));
            Files.writeString(html, driver.getPageSource());
            log.info("[KREAM 실패 덤프 저장] category={}, screenshot={}, html={}",
                    category.fileName(), png, html);
        } catch (IOException | WebDriverException e) {
            log.warn("[KREAM 실패 덤프 저장 실패] category={}", category.fileName(), e);
        }
    }

    private static void logScrollState(ChromeDriver driver, Category category, String phase, int collected) {
        try {
            Object state = driver.executeScript("""
                    const cards = document.querySelectorAll(arguments[0]);
                    const last = cards[cards.length - 1]?.getBoundingClientRect();
                    return {cards: cards.length, scrollY: window.scrollY,
                        height: document.scrollingElement?.scrollHeight, viewport: window.innerHeight,
                        lastCardBottom: last?.bottom ?? null};
                    """, CARD_SELECTOR);
            log.info("[KREAM 스크롤 상태] category={}, phase={}, collected={}, dom={}",
                    category.fileName(), phase, collected, state);
        } catch (WebDriverException e) {
            log.warn("[KREAM 스크롤 상태 확인 실패] category={}, phase={}", category.fileName(), phase);
        }
    }

    private static void logScrollRequests(ChromeDriver driver, Category category) {
        var mapper = new ObjectMapper();
        try {
            int responses = 0;
            for (var entry : driver.manage().logs().get(LogType.PERFORMANCE)) {
                var event = mapper.readTree(entry.getMessage()).path("message");
                var params = event.path("params");
                String type = params.path("type").asText();
                if (!"XHR".equals(type) && !"Fetch".equals(type)) {
                    continue;
                }
                switch (event.path("method").asText()) {
                    case "Network.requestWillBeSent" -> log.info("[KREAM 스크롤 요청] category={}, id={}, url={}",
                            category.fileName(), params.path("requestId").asText(),
                            params.path("request").path("url").asText().split("[?#]", 2)[0]);
                    case "Network.responseReceived" -> {
                        responses++;
                        log.info("[KREAM 스크롤 응답] category={}, id={}, status={}, url={}",
                                category.fileName(), params.path("requestId").asText(),
                                params.path("response").path("status").asInt(),
                                params.path("response").path("url").asText().split("[?#]", 2)[0]);
                    }
                    case "Network.loadingFailed" -> log.warn("[KREAM 스크롤 요청 실패] category={}, id={}, error={}",
                            category.fileName(), params.path("requestId").asText(), params.path("errorText").asText());
                    default -> { }
                }
            }
            log.info("[KREAM 스크롤 응답 집계] category={}, fetchResponses={}", category.fileName(), responses);
        } catch (IOException | WebDriverException e) {
            log.warn("[KREAM 스크롤 네트워크 확인 실패] category={}", category.fileName(), e);
        }
    }

    private static int readCards(JavascriptExecutor browser, Map<String, ProductCard> products) {
        int previousSize = products.size();
        List<?> rows = (List<?>) browser.executeScript(READ_CARDS, CARD_SELECTOR);
        for (Object result : rows) {
            Map<?, ?> row = (Map<?, ?>) result;
            products.putIfAbsent((String) row.get("href"), new ProductCard(
                    (String) row.get("productName"),
                    (String) row.get("brandName"),
                    ((Number) row.get("price")).intValue(),
                    (String) row.get("imageUrl")
            ));
        }
        return products.size() - previousSize;
    }

    private record Category(String fileName, String url) {
    }

    public record ProductCard(String productName, String brandName, int price, String imageUrl) {
    }
}
