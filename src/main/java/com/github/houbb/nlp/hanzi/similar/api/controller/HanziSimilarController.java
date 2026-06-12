package com.github.houbb.nlp.hanzi.similar.api.controller;

import com.github.houbb.nlp.hanzi.similar.api.common.ApiResult;
import com.github.houbb.nlp.hanzi.similar.api.dto.SimilarListResult;
import com.github.houbb.nlp.hanzi.similar.api.dto.SimilarityResult;
import com.github.houbb.nlp.hanzi.similar.api.ratelimit.RateLimit;
import com.github.houbb.nlp.hanzi.similar.api.service.HanziSimilarService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Api(tags = "汉字相似度 API")
@RestController
@RequestMapping("/api")
public class HanziSimilarController {

    @Resource
    private HanziSimilarService hanziSimilarService;

    @ApiOperation("计算两个汉字的相似度")
    @GetMapping("/similar")
    @RateLimit(value = 20.0, key = "api.similar")
    public ApiResult<SimilarityResult> getSimilarity(
            @ApiParam(value = "第一个汉字", required = true, example = "末")
            @RequestParam("char1") String char1,
            @ApiParam(value = "第二个汉字", required = true, example = "未")
            @RequestParam("char2") String char2) {

        SimilarityResult result = hanziSimilarService.calculateSimilarity(char1, char2);
        return ApiResult.success(result);
    }

    @ApiOperation("获取汉字的相似字列表")
    @GetMapping("/similar/list")
    @RateLimit(value = 15.0, key = "api.similar.list")
    public ApiResult<SimilarListResult> getSimilarList(
            @ApiParam(value = "查询的汉字", required = true, example = "爱")
            @RequestParam("char") String sourceChar,
            @ApiParam(value = "返回数量限制", required = false, defaultValue = "10", example = "10")
            @RequestParam(value = "limit", required = false, defaultValue = "10") int limit) {

        SimilarListResult result = hanziSimilarService.getSimilarList(sourceChar, limit);
        return ApiResult.success(result);
    }

}
