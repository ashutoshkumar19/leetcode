import axios from 'axios';
import * as cheerio from 'cheerio';

class WebCrawler {
    private readonly targetHost: string;
    private readonly concurrency: number;
    private readonly maxPages: number;

    // Set to keep track of visited URLs to avoid duplicates.
    private readonly visited = new Set<string>();

    constructor(startUrl: string, concurrency: number = 5, maxPages: number = 1000) {
        this.targetHost = new URL(startUrl).hostname.toLowerCase();
        this.concurrency = Math.max(1, concurrency);
        this.maxPages = Math.max(1, maxPages);
    }

    async crawl(startUrl: string): Promise<string[]> {
        const normalizedStartUrl = this.normalize(startUrl);

        if (!normalizedStartUrl || !this.isSameHost(normalizedStartUrl)) {
            throw new Error('Invalid starting URL');
        }

        this.visited.add(normalizedStartUrl);
        let currentLevel: string[] = [normalizedStartUrl];

        // Continue until there are no more discovered URLs to crawl.
        while (currentLevel.length > 0) {
            console.log(`Crawling ${currentLevel.length} URLs...`);

            // Fetch all URLs at this BFS level concurrently.
            const results = await this.mapConcurrent(currentLevel, this.concurrency, (url) =>
                this.fetchLinks(url),
            );

            const nextLevel: string[] = [];

            // Process results and build the next BFS level.
            for (const links of results) {
                for (const link of links) {
                    if (this.visited.size >= this.maxPages) break;

                    if (!this.visited.has(link)) {
                        this.visited.add(link);
                        nextLevel.push(link);
                    }
                }

                if (this.visited.size >= this.maxPages) break;
            }

            console.log(`Total discovered: ${this.visited.size}`);

            currentLevel = nextLevel;
        }

        return Array.from(this.visited);
    }

    private async fetchLinks(url: string): Promise<string[]> {
        try {
            const response = await axios.get<string>(url, {
                headers: {
                    'User-Agent': 'InterviewCrawler/1.0',
                },
                timeout: 5000,
                responseType: 'text',
                maxRedirects: 5,
            });

            // Ignore non-HTML responses.
            const contentType = response.headers['content-type'] ?? '';

            if (!contentType.toString().includes('text/html')) {
                return [];
            }

            const html = response.data;

            // Resolve links relative to the final URL after redirects.
            const finalUrl = (response.request as any)?.res?.responseUrl || url;

            const normalizedFinalUrl = this.normalize(finalUrl);

            if (!normalizedFinalUrl || !this.isSameHost(normalizedFinalUrl)) {
                return [];
            }

            const $ = cheerio.load(html);
            const links = new Set<string>();

            $('a[href]').each((_, element) => {
                const href = $(element).attr('href');

                if (!href) return;

                try {
                    const absoluteUrl = new URL(href, normalizedFinalUrl).toString();
                    const normalizedUrl = this.normalize(absoluteUrl);

                    if (normalizedUrl && this.isSameHost(normalizedUrl)) {
                        links.add(normalizedUrl);
                    }
                } catch {
                    // Ignore malformed URLs.
                }
            });

            return Array.from(links);
        } catch (error) {
            if (axios.isAxiosError(error)) {
                console.error(`Failed to crawl ${url}: ${error.message}`);
            } else {
                console.error(`Failed to crawl ${url}:`, error);
            }

            return [];
        }
    }

    // Executes asynchronous tasks with bounded concurrency.
    private async mapConcurrent<T, R>(
        items: T[],
        concurrency: number,
        mapper: (item: T) => Promise<R>,
    ): Promise<R[]> {
        const results = new Array<R>(items.length);
        let nextIndex = 0;

        async function worker(): Promise<void> {
            while (true) {
                const index = nextIndex++;

                if (index >= items.length) return;

                results[index] = await mapper(items[index]);
            }
        }

        const workerCount = Math.min(concurrency, items.length);

        await Promise.all(Array.from({ length: workerCount }, () => worker()));

        return results;
    }

    private isSameHost(url: string): boolean {
        try {
            return new URL(url).hostname.toLowerCase() === this.targetHost;
        } catch {
            return false;
        }
    }

    private normalize(url: string): string | null {
        try {
            const parsed = new URL(url);

            if (parsed.protocol !== 'http:' && parsed.protocol !== 'https:') {
                return null;
            }

            // Fragments do not represent separate pages.
            parsed.hash = '';

            return parsed.toString();
        } catch {
            return null;
        }
    }
}

async function main(): Promise<void> {
    const startTs = performance.now();

    const startUrl = 'https://github.com/ashutoshkumar19';

    const crawler = new WebCrawler(
        startUrl,
        10, // concurrency
        100, // max pages
    );

    const pages = await crawler.crawl(startUrl);

    console.log('\nCrawl completed!');
    console.log(`Total pages crawled: ${pages.length}`);

    pages.forEach((url) => console.log(url));

    const endTs = performance.now();
    console.log(`\nTime taken: ${(endTs - startTs).toFixed(2)} ms`);
}

main()
    .then(() => console.log('Crawl finished successfully.'))
    .catch(console.error);
