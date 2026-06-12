package com.github.houbb.nlp.hanzi.similar.api.service.impl;

import com.github.houbb.nlp.hanzi.similar.api.common.ErrorCode;
import com.github.houbb.nlp.hanzi.similar.api.dto.SimilarListResult;
import com.github.houbb.nlp.hanzi.similar.api.dto.SimilarityResult;
import com.github.houbb.nlp.hanzi.similar.api.exception.BusinessException;
import com.github.houbb.nlp.hanzi.similar.api.service.HanziSimilarService;
import com.github.houbb.nlp.hanzi.similar.util.HanziSimilarHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HanziSimilarServiceImpl implements HanziSimilarService {

    private static final int DEFAULT_LIMIT = 10;

    @Override
    public SimilarityResult calculateSimilarity(String char1, String char2) {
        char c1 = validateAndGetChar(char1, "char1");
        char c2 = validateAndGetChar(char2, "char2");

        double similarity = HanziSimilarHelper.similar(c1, c2);

        return new SimilarityResult(char1, char2, similarity);
    }

    @Override
    public SimilarListResult getSimilarList(String sourceChar, int limit) {
        char c = validateAndGetChar(sourceChar, "char");

        if (limit <= 0) {
            limit = DEFAULT_LIMIT;
        }

        List<String> similarChars = HanziSimilarHelper.similarList(c, limit);

        return new SimilarListResult(sourceChar, limit, similarChars);
    }

    private char validateAndGetChar(String str, String paramName) {
        if (str == null || str.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_EMPTY, "参数 " + paramName + " 不能为空");
        }

        String trimmed = str.trim();
        if (trimmed.length() != 1) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "参数 " + paramName + " 必须是单个汉字字符，当前长度: " + trimmed.length());
        }

        char c = trimmed.charAt(0);
        if (!isChineseChar(c)) {
            throw new BusinessException(ErrorCode.INVALID_CHARACTER,
                    "参数 " + paramName + " 必须是有效的汉字字符");
        }

        return c;
    }

    private boolean isChineseChar(char c) {
        Character.UnicodeBlock ub = Character.UnicodeBlock.of(c);
        return ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_B
                || ub == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || ub == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS_SUPPLEMENT;
    }

}
