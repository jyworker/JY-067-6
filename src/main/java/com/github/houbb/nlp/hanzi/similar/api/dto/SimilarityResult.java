package com.github.houbb.nlp.hanzi.similar.api.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel(description = "汉字相似度计算结果")
public class SimilarityResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "第一个汉字", example = "末")
    private String char1;

    @ApiModelProperty(value = "第二个汉字", example = "未")
    private String char2;

    @ApiModelProperty(value = "相似度分数 (0.0 - 1.0)", example = "0.9629629629629629")
    private double similarity;

    public SimilarityResult() {
    }

    public SimilarityResult(String char1, String char2, double similarity) {
        this.char1 = char1;
        this.char2 = char2;
        this.similarity = similarity;
    }

    public String getChar1() {
        return char1;
    }

    public void setChar1(String char1) {
        this.char1 = char1;
    }

    public String getChar2() {
        return char2;
    }

    public void setChar2(String char2) {
        this.char2 = char2;
    }

    public double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(double similarity) {
        this.similarity = similarity;
    }

}
