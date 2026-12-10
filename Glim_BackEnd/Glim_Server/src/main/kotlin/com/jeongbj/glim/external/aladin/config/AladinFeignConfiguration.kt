package com.jeongbj.glim.external.aladin.config

import feign.RequestInterceptor
import org.springframework.context.annotation.Bean

class AladinFeignConfiguration {
    @Bean
    fun aladinRequestInterceptor(properties: AladinProperties): RequestInterceptor =
        AladinRequestInterceptor(properties)
}
