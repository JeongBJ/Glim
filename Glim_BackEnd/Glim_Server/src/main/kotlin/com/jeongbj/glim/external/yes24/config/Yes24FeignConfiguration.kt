package com.jeongbj.glim.external.yes24.config

import feign.RequestInterceptor
import org.springframework.context.annotation.Bean

class Yes24FeignConfiguration {
    @Bean
    fun yes24RequestInterceptor(properties: Yes24Properties): RequestInterceptor =
        Yes24RequestInterceptor(properties)
}
