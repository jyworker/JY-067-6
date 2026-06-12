package com.github.houbb.nlp.hanzi.similar.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;

@ApiModel(description = "相似汉字列表结果")
public class SimilarListResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "查询的汉字", example = "爱")
    private String sourceChar;

    @ApiModelProperty(value = "返回数量限制", example = "10")
    private int limit;

    @ApiModelProperty(value = "相似汉字列表", example = "[\"爰\", \"爯\", \"受\", \"爭\", \"妥\"]")
    private List<String> similarChars;

    @ApiModelProperty(value = "实际返回数量", example = "10")
    private int count;

    public SimilarListResult() {
    }

    public SimilarListResult(String sourceChar, int limit, List<String> similarChars) {
        this.sourceChar = sourceChar;
        this.limit = limit;
        this.similarChars = similarChars;
        this.count = similarChars != null ? similarChars.size() : 0;
    }

    public String getSourceChar() {
        return sourceChar;
    }

    public void setSourceChar(String sourceChar) {
        this.sourceChar = sourceChar;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    public List<String> getSimilarChars() {
        return similarChars;
    }

    public void setSimilarChars(List<String> similarChars) {
        this.similarChars = similarChars;
        this.count = similarChars != null ? similarChars.size() : 0;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

}
