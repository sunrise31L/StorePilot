package com.sky.ai.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 商品知识库 RAG 服务
 * 基于 pgvector 向量检索实现语义搜索商品
 *
 * 当前为占位实现，后续接入 pgvector 向量存储
 */
@Service
@Slf4j
public class ProductRagService {

    /**
     * 语义搜索商品
     */
    public String search(String query) {
        log.info("RAG search: {}", query);
        // TODO: 接入 pgvector 向量检索
        return "RAG向量检索功能开发中，敬请期待。";
    }
}
