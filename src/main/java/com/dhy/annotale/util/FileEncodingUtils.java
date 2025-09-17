package com.dhy.annotale.util;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件编码检测和处理工具类
 * 解决大文件读取时的乱码问题
 */
public class FileEncodingUtils {
    
    private static final int BUFFER_SIZE = 8192; // 8KB缓冲区
    private static final int MAX_FILE_SIZE_FOR_MEMORY = 10 * 1024 * 1024; // 10MB
    
    /**
     * 检测文件编码
     */
    public static Charset detectFileEncoding(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        
        // 方法1: 尝试使用BOM检测
        Charset bomCharset = detectBOM(filePath);
        if (bomCharset != null) {
            return bomCharset;
        }
        
        // 方法2: 尝试常见编码
        Charset[] commonCharsets = {
            StandardCharsets.UTF_8,
//            StandardCharsets.GBK,
//            StandardCharsets.GB2312,
            StandardCharsets.ISO_8859_1,
            StandardCharsets.UTF_16,
            StandardCharsets.UTF_16LE,
            StandardCharsets.UTF_16BE
        };
        
        for (Charset charset : commonCharsets) {
            if (isValidEncoding(filePath, charset)) {
                return charset;
            }
        }
        
        // 默认返回UTF-8
        return StandardCharsets.UTF_8;
    }
    
    /**
     * 检测BOM标记
     */
    private static Charset detectBOM(String filePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath)) {
            byte[] bom = new byte[4];
            int bytesRead = fis.read(bom);
            
            if (bytesRead >= 3) {
                // UTF-8 BOM: EF BB BF
                if (bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
                    return StandardCharsets.UTF_8;
                }
                
                // UTF-16 LE BOM: FF FE
                if (bom[0] == (byte) 0xFF && bom[1] == (byte) 0xFE) {
                    return StandardCharsets.UTF_16LE;
                }
                
                // UTF-16 BE BOM: FE FF
                if (bom[0] == (byte) 0xFE && bom[1] == (byte) 0xFF) {
                    return StandardCharsets.UTF_16BE;
                }
            }
        }
        return null;
    }
    
    /**
     * 验证编码是否有效
     */
    private static boolean isValidEncoding(String filePath, Charset charset) {
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), charset)) {
            // 读取前几行验证编码
            for (int i = 0; i < 10; i++) {
                String line = reader.readLine();
                if (line == null) break;
                
                // 检查是否包含乱码字符
                if (containsGarbledCharacters(line)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 检查是否包含乱码字符
     */
    private static boolean containsGarbledCharacters(String text) {
        // 检查常见的乱码字符模式
        String garbledPattern = "[\uFFFD\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F-\u009F]";
        return text.matches(".*" + garbledPattern + ".*");
    }
    
    /**
     * 智能读取文件内容
     */
    public static String readFileContent(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        long fileSize = Files.size(path);
        
        // 检测文件编码
        Charset charset = detectFileEncoding(filePath);
        
        // 根据文件大小选择读取策略
        if (fileSize > MAX_FILE_SIZE_FOR_MEMORY) {
            return readLargeFile(filePath, charset);
        } else {
            return readSmallFile(filePath, charset);
        }
    }
    
    /**
     * 读取小文件（直接加载到内存）
     */
    private static String readSmallFile(String filePath, Charset charset) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), charset)) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
    
    /**
     * 读取大文件（分块读取）
     */
    private static String readLargeFile(String filePath, Charset charset) throws IOException {
        StringBuilder content = new StringBuilder();
        char[] buffer = new char[BUFFER_SIZE];
        
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), charset)) {
            int charsRead;
            while ((charsRead = reader.read(buffer)) != -1) {
                content.append(buffer, 0, charsRead);
                
                // 检查内存使用情况
                if (content.length() > 50 * 1024 * 1024) { // 50MB
                    throw new IOException("文件过大，无法完全加载到内存中。建议使用分页读取功能。");
                }
            }
        }
        return content.toString();
    }
    
    /**
     * 分块读取文件（用于大文件处理）todo 还没有使用该方法
     */
    public static List<String> readFileInChunks(String filePath, int chunkSize) throws IOException {
        Charset charset = detectFileEncoding(filePath);
        List<String> chunks = new ArrayList<>();
        
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), charset)) {
            StringBuilder chunk = new StringBuilder();
            String line;
            int lineCount = 0;
            
            while ((line = reader.readLine()) != null) {
                chunk.append(line).append("\n");
                lineCount++;
                
                if (lineCount >= chunkSize) {
                    chunks.add(chunk.toString());
                    chunk.setLength(0);
                    lineCount = 0;
                }
            }
            
            // 添加最后一个块
            if (chunk.length() > 0) {
                chunks.add(chunk.toString());
            }
        }
        
        return chunks;
    }
    
    /**
     * 获取文件信息
     */
    public static FileInfo getFileInfo(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        long fileSize = Files.size(path);
        Charset charset = detectFileEncoding(filePath);
        
        return new FileInfo(filePath, fileSize, charset.name());
    }
    
    /**
     * 文件信息类
     */
    public static class FileInfo {
        private final String filePath;
        private final long fileSize;
        private final String encoding;
        
        public FileInfo(String filePath, long fileSize, String encoding) {
            this.filePath = filePath;
            this.fileSize = fileSize;
            this.encoding = encoding;
        }
        
        public String getFilePath() { return filePath; }
        public long getFileSize() { return fileSize; }
        public String getEncoding() { return encoding; }
        public String getFileSizeFormatted() {
            if (fileSize < 1024) return fileSize + " B";
            if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
            if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
            return String.format("%.1f GB", fileSize / (1024.0 * 1024.0 * 1024.0));
        }
        
        @Override
        public String toString() {
            return String.format("文件: %s, 大小: %s, 编码: %s", 
                filePath, getFileSizeFormatted(), encoding);
        }
    }
}
