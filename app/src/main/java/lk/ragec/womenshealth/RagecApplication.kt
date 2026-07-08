package lk.ragec.womenshealth

import android.app.Application
import lk.ragec.womenshealth.data.local.AppDatabase
import lk.ragec.womenshealth.data.remote.NetworkModule
import lk.ragec.womenshealth.data.repository.ArticleRepository
import lk.ragec.womenshealth.data.repository.VideoRepository

class RagecApplication : Application() {

    lateinit var articleRepository: ArticleRepository
        private set
    lateinit var videoRepository: VideoRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)

        articleRepository = ArticleRepository(
            api = NetworkModule.wordPressApi,
            bookmarkDao = db.bookmarkDao()
        )

        videoRepository = VideoRepository(
            httpClient = NetworkModule.okHttpClient,
            channelId = "UChRtqd90FVF7_jVihG6UmKQ"
        )
    }
}
