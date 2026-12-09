package com.jeongbj.glim.external.yes24.config

import feign.RequestInterceptor
import feign.RequestTemplate
import org.springframework.stereotype.Component

@Component
class Yes24RequestInterceptor(
    private val properties: Yes24Properties
) : RequestInterceptor {
    override fun apply(template: RequestTemplate) {
        template.header("X-Api-Key", properties.apiKey)
    }
}
