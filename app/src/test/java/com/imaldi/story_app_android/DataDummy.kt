package com.imaldi.story_app_android

import com.imaldi.story_app_android.data.remote.response.ListStoryItem

object DataDummy {
    fun generateDummyStoryResponse(): List<ListStoryItem> {
        val items = ArrayList<ListStoryItem>()
        for (i in 0..10) {
            val story = ListStoryItem(
                id = "story-$i",
                name = "User $i",
                description = "Description $i",
                photoUrl = "https://story-api.dicoding.dev/images/stories/photos-$i.jpg",
                createdAt = "2026-12-23T10:00:00Z",
                lat = -6.2 + i * 0.01,
                lon = 106.8 + i * 0.01
            )
            items.add(story)
        }
        return items
    }
}
