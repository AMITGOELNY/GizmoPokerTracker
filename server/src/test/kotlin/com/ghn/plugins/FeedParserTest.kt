package com.ghn.plugins

import com.ghn.gizmodb.common.models.NewsCategory
import com.ghn.repository.RepositoryTestBase
import com.prof18.rssparser.RssParser
import it.skrape.core.htmlDocument
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class FeedParserTest : RepositoryTestBase() {
    @Test
    fun upswingPreservesArticleMetadata() {
        val html = """
            <div class="fl-post-grid-post">
            <div class="fl-post-grid-image"><a href="/article"><img src="/pic"></a></div>
            <h2 class="fl-post-grid-title"><a href="/article">Strategy By Author | May 3, 2026</a></h2>
            </div>
        """.trimIndent()
        val item = htmlDocument(html) { parseUpswing(db) }.single()
        assertEquals("Strategy", item.title)
        assertEquals("/pic", item.image)
        assertEquals("2026-05-03", item.pubDate.toString())
        assertEquals(NewsCategory.STRATEGY, item.category)
    }

    @Test
    fun cardsChatPreservesRepeatedPostsAndRejectsMalformedDates() {
        val post = """
            <li class="wp-block-post">
            <a href="/story"><img src="/pic"></a><time>May 3, 2026</time><h2>Story</h2>
            </li>
        """.trimIndent()
        val items = htmlDocument("<ul>$post$post</ul>") { parseCardsChat(db) }
        assertEquals(listOf("Story", "Story"), items.map { it.title })
        assertEquals(NewsCategory.NEWS, items.first().category)
        assertFails { htmlDocument(post.replace("May 3, 2026", "unknown")) { parseCardsChat(db) } }
    }

    @Test
    fun galfondResolvesRelativeLinks() {
        val post = """
            <article class="blog-basic-grid--container"><a href="/guide"><img src="/pic"></a>
            <time>5/3/26</time><h1>Guide</h1></article>
        """.trimIndent()
        val item = htmlDocument(post) { parseGalfond(db) }.single()
        assertEquals("https://www.philgalfond.com/guide", item.link)
        assertEquals("2026-05-03", item.pubDate.toString())
    }

    @Test
    fun rssSkipsIncompleteItems() = runTest {
        val feed = """
            <rss version="2.0"><channel><title>Fixture</title>
            <item><title>News</title><description>Details</description><link>http://localhost/news</link>
            <pubDate>Sun, 03 May 2026 12:00:00 +0000</pubDate></item>
            <item><title>Incomplete</title></item></channel></rss>
        """.trimIndent()
        val item = RssParser().parse(feed).toFeedRecords(db).single()
        assertEquals("News", item.title)
        assertEquals("2026-05-03", item.pubDate.toString())
    }
}
