package com.github.houbb.nlp.hanzi.similar.api.service;

import com.github.houbb.nlp.hanzi.similar.api.dto.SimilarListResult;
import com.github.houbb.nlp.hanzi.similar.api.dto.SimilarityResult;

public interface HanziSimilarService {

    SimilarityResult calculateSimilarity(String char1, String char2);

    SimilarListResult getSimilarList(String sourceChar, int limit);

}
