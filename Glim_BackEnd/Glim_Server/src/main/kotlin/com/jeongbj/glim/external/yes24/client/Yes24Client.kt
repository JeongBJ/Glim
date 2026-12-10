package com.jeongbj.glim.external.yes24.client

import com.jeongbj.glim.external.yes24.dto.Yes24Response
import com.jeongbj.glim.external.yes24.config.Yes24FeignConfiguration
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(name = "yes24Client", url = "\${yes24.base-url}", configuration = [Yes24FeignConfiguration::class])
interface Yes24Client {
    @GetMapping("/goods/itemList")
    fun itemList(
        @RequestParam query: String,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "100") pageSize: Int,
        @RequestParam(defaultValue = "BOOK") category: String = "BOOK"
    ): Yes24Response

    @GetMapping("/goods/itemDetail")
    fun itemDetail(
        @RequestParam(defaultValue = "ISBN13") searchType: String = "ISBN13",
        @RequestParam query: String
    ): Yes24Response

    @GetMapping("/category/bestseller")
    fun bestseller(
        @RequestParam categoryId: String,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "100") pageSize: Int
    ): Yes24Response

    @GetMapping("/category/newproduct")
    fun newProducts(
        @RequestParam categoryId: String,
        @RequestParam(defaultValue = "RegDate") sort: String = "RegDate",
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "100") pageSize: Int
    ): Yes24Response
}
