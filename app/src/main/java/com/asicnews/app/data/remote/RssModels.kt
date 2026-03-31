package com.asicnews.app.data.remote

import org.simpleframework.xml.Element
import org.simpleframework.xml.ElementList
import org.simpleframework.xml.Root

@Root(name = "rss", strict = false)
data class RssFeed(
    @field:Element(name = "channel")
    @param:Element(name = "channel")
    val channel: RssChannel? = null
)

@Root(name = "channel", strict = false)
data class RssChannel(
    @field:Element(name = "title", required = false)
    @param:Element(name = "title", required = false)
    val title: String? = null,

    @field:ElementList(name = "item", inline = true, required = false)
    @param:ElementList(name = "item", inline = true, required = false)
    val items: List<RssItem>? = null
)

@Root(name = "item", strict = false)
data class RssItem(
    @field:Element(name = "title", required = false)
    @param:Element(name = "title", required = false)
    val title: String? = null,

    @field:Element(name = "description", required = false)
    @param:Element(name = "description", required = false)
    val description: String? = null,

    @field:Element(name = "link", required = false)
    @param:Element(name = "link", required = false)
    val link: String? = null,

    @field:Element(name = "pubDate", required = false)
    @param:Element(name = "pubDate", required = false)
    val pubDate: String? = null,

    @field:Element(name = "enclosure", required = false)
    @param:Element(name = "enclosure", required = false)
    val enclosure: RssEnclosure? = null
)

@Root(name = "enclosure", strict = false)
data class RssEnclosure(
    @field:Element(name = "url", required = false)
    @param:Element(name = "url", required = false)
    val url: String? = null,

    @field:Element(name = "type", required = false)
    @param:Element(name = "type", required = false)
    val type: String? = null
)
