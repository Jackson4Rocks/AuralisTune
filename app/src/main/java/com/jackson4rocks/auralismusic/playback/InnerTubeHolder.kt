package com.jackson4rocks.auralismusic.playback

import android.content.Context
import com.metrolist.innertubex.InnerTube
import com.metrolist.innertubex.extraction.YouTubeStreams
import com.metrolist.innertubex.extraction.potoken.WebViewTokenProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import com.jackson4rocks.auralismusic.data.AccountRepository

object InnerTubeHolder {
    private var _innerTube: InnerTube? = null
    private var _tokenProvider: WebViewTokenProvider? = null
    private var _streams: YouTubeStreams? = null
    private var _accountRepository: AccountRepository? = null

    val innerTube: InnerTube
        get() = _innerTube ?: error("InnerTube not initialized")

    val streams: YouTubeStreams
        get() = _streams ?: error("InnerTube not initialized")

    val accountRepository: AccountRepository
        get() = _accountRepository ?: error("InnerTube not initialized")

    val tokenProvider: WebViewTokenProvider?
        get() = _tokenProvider

    @Synchronized
    fun init(context: Context) {
        if (_innerTube != null) return
        val appContext = context.applicationContext
        val httpClient = HttpClient(OkHttp)
        val tube = InnerTube(httpClient = httpClient)
        val provider = WebViewTokenProvider(appContext)
        val accountRepo = AccountRepository(appContext)
        _innerTube = tube
        _tokenProvider = provider
        _streams = YouTubeStreams(tube, tokenProvider = provider)
        _accountRepository = accountRepo
        accountRepo.getCookie()?.let { tube.cookie = it }
    }

    fun ensure(context: Context): InnerTube {
        if (_innerTube == null) init(context)
        return _innerTube!!
    }

    fun applyCookie(cookie: String?) {
        val tube = _innerTube ?: return
        tube.cookie = cookie
        _accountRepository?.setCookie(cookie)
    }
}