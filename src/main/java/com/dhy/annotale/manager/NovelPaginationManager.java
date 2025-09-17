package com.dhy.annotale.manager;

import java.util.List;

public class NovelPaginationManager {
    
    private final List<String> allComments;
    private final int commentsPerPage;
    private final int totalPages;
    private final int totalComments;
    
    public NovelPaginationManager(List<String> allComments, int commentsPerPage) {
        this.allComments = allComments;
        this.commentsPerPage = commentsPerPage;
        this.totalComments = allComments.size();
        this.totalPages = (int) Math.ceil((double) totalComments / commentsPerPage);
    }
    
    /**
     * 获取指定页的注释
     */
    public List<String> getCommentsForPage(int page) {
        if (page < 1 || page > totalPages) {
            throw new IllegalArgumentException("页码超出范围: " + page + ", 总页数: " + totalPages);
        }
        
        int startIndex = (page - 1) * commentsPerPage;
        int endIndex = Math.min(startIndex + commentsPerPage, totalComments);
        
        return allComments.subList(startIndex, endIndex);
    }
    
    /**
     * 获取当前页的注释范围信息
     */
    public PageInfo getPageInfo(int page) {
        if (page < 1 || page > totalPages) {
            throw new IllegalArgumentException("页码超出范围: " + page + ", 总页数: " + totalPages);
        }
        
        int startIndex = (page - 1) * commentsPerPage;
        int endIndex = Math.min(startIndex + commentsPerPage, totalComments);
        int commentCount = endIndex - startIndex;
        
        return new PageInfo(page, totalPages, startIndex + 1, endIndex, commentCount);
    }
    
    /**
     * 检查页码是否有效
     */
    public boolean isValidPage(int page) {
        return page >= 1 && page <= totalPages;
    }
    
    /**
     * 获取总页数
     */
    public int getTotalPages() {
        return totalPages;
    }
    
    /**
     * 获取总注释数
     */
    public int getTotalComments() {
        return totalComments;
    }
    
    /**
     * 获取每页注释数
     */
    public int getCommentsPerPage() {
        return commentsPerPage;
    }
    
    /**
     * 页面信息类
     */
    public static class PageInfo {
        private final int currentPage;
        private final int totalPages;
        private final int startCommentIndex;
        private final int endCommentIndex;
        private final int commentCount;
        
        public PageInfo(int currentPage, int totalPages, int startCommentIndex, int endCommentIndex, int commentCount) {
            this.currentPage = currentPage;
            this.totalPages = totalPages;
            this.startCommentIndex = startCommentIndex;
            this.endCommentIndex = endCommentIndex;
            this.commentCount = commentCount;
        }
        
        public int getCurrentPage() {
            return currentPage;
        }
        
        public int getTotalPages() {
            return totalPages;
        }
        
        public int getStartCommentIndex() {
            return startCommentIndex;
        }
        
        public int getEndCommentIndex() {
            return endCommentIndex;
        }
        
        public int getCommentCount() {
            return commentCount;
        }
        
        @Override
        public String toString() {
            return String.format("第%d页 (共%d页) - 注释%d-%d (共%d个)", 
                currentPage, totalPages, startCommentIndex, endCommentIndex, commentCount);
        }
    }
} 