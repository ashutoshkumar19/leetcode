package org.ashutosh.java.lld;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.net.URI;
import java.util.*;
import java.util.concurrent.*;

public class WebCrawler {

    private final ExecutorService executor;
    private final String targetHost;
    private final int maxPages;

    // Only the main thread modifies these collections.

    // Set<String> visited = ConcurrentHashMap.newKeySet();
    private final Set<String> visited = new LinkedHashSet<>();

    public WebCrawler(String startUrl, int threadCount, int maxPages) {
        URI startUri = URI.create(startUrl);

        this.targetHost = startUri.getHost().toLowerCase();
        this.maxPages = maxPages;
        this.executor = Executors.newFixedThreadPool(threadCount);
    }

    public List<String> crawl(String startUrl) throws InterruptedException {
        String start = normalize(startUrl);

        if (start == null || !isSameHost(start)) {
            throw new IllegalArgumentException("Invalid start URL");
        }

        // BFS starts with the starting URL.
        List<String> currentLevel = new ArrayList<>();
        visited.add(start);
        currentLevel.add(start);

        while (!currentLevel.isEmpty() && visited.size() < maxPages) {

            // Create one task per URL in the current BFS level.
            List<Callable<Set<String>>> tasks = new ArrayList<>();

            for (String url : currentLevel) {
                tasks.add(() -> fetchLinks(url));
            }

            // Fetch pages concurrently and wait for this level to finish.
            List<Future<Set<String>>> futures = executor.invokeAll(tasks);

            // URLs discovered here will be crawled in the next BFS level.
            List<String> nextLevel = new ArrayList<>();

            for (Future<Set<String>> future : futures) {
                try {
                    Set<String> links = future.get();

                    for (String link : links) {
                        if (visited.size() >= maxPages) {
                            break;
                        }

                        // Add only new URLs.
                        if (visited.add(link)) {
                            nextLevel.add(link);
                        }
                    }

                } catch (ExecutionException e) {
                    // A failed page should not stop the entire crawl.
                    System.err.println("Fetch failed: " + e.getCause());
                }
            }

            System.out.println("Finished level. Total discovered: " + visited.size());

            currentLevel = nextLevel;
        }

        return new ArrayList<>(visited);
    }

    // Fetch HTML and extract same-host links.
    private Set<String> fetchLinks(String url) {
        Set<String> links = new HashSet<>();

        try {
            Document document = Jsoup.connect(url)
                    .userAgent("InterviewCrawler/1.0")
                    .timeout(5000)
                    .get();

            for (Element element : document.select("a[href]")) {
                String absoluteUrl = element.attr("abs:href");
                String normalized = normalize(absoluteUrl);

                if (normalized != null && isSameHost(normalized)) {
                    links.add(normalized);
                }
            }

        } catch (Exception e) {
            System.err.println("Failed to crawl " + url + ": " + e.getMessage());
        }

        return links;
    }

    // Check whether a URL belongs to the target hostname.
    private boolean isSameHost(String url) {
        try {
            URI uri = URI.create(url);

            return uri.getHost() != null
                    && uri.getHost().equalsIgnoreCase(targetHost);

        } catch (Exception e) {
            return false;
        }
    }

    // Normalize URLs and remove fragments.
    private String normalize(String url) {
        try {
            URI uri = URI.create(url.trim()).normalize();

            String scheme = uri.getScheme();
            String host = uri.getHost();

            if (scheme == null || host == null) {
                return null;
            }

            scheme = scheme.toLowerCase();

            // Only crawl HTTP and HTTPS.
            if (!scheme.equals("http") && !scheme.equals("https")) {
                return null;
            }

            URI normalized = new URI(
                    scheme,
                    uri.getUserInfo(),
                    host.toLowerCase(),
                    uri.getPort(),
                    uri.getPath(),
                    uri.getQuery(),
                    null // Remove fragment
            );

            return normalized.toString();

        } catch (Exception e) {
            return null;
        }
    }

    public void shutdown() {
        executor.shutdown();
    }

    public static void main(String[] args) throws InterruptedException {
        long startTime = System.currentTimeMillis();

        // String startUrl = "https://example.com";
        String startUrl = "https://github.com/ashutoshkumar19";

        WebCrawler crawler = new WebCrawler(
                startUrl,
                5, // Number of worker threads
                100 // Maximum pages
        );

        try {
            List<String> crawledPages = crawler.crawl(startUrl);

            System.out.println("\nCrawl completed!");
            System.out.println("Total pages: " + crawledPages.size());

            crawledPages.forEach(System.out::println);

        } finally {
            crawler.shutdown();
        }

        long endTime = System.currentTimeMillis();
        System.out.println("Execution time: " + (endTime - startTime) + " ms");
    }
}
