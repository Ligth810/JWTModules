package com.example.common.file;

import org.apache.commons.lang3.StringUtils;

/**
 * 媒体类型工具类
 *
 */
public class MimeTypeUtils {
    public static final String IMAGE_PNG = "image/png";

    public static final String IMAGE_JPG = "image/jpg";

    public static final String IMAGE_JPEG = "image/jpeg";

    public static final String IMAGE_BMP = "image/bmp";

    public static final String IMAGE_GIF = "image/gif";

    public static final String[] IMAGE_EXTENSION = { "bmp", "gif", "jpg", "jpeg", "png" };

    // 头像/图片上传白名单
    public static final String[] IMAGE_UPLOAD_EXTENSION = { "jpg", "jpeg", "png", "webp" };

    public static final String[] FLASH_EXTENSION = { "swf", "flv" };

    public static final String[] MEDIA_EXTENSION = { "swf", "flv", "mp3", "wav", "wma", "wmv", "mid", "avi", "mpg",
            "asf", "rm", "rmvb" };

    public static final String[] VIDEO_EXTENSION = { "mp4", "avi", "rmvb" };

    public static final String[] DEFAULT_ALLOWED_EXTENSION = {
            // 图片
            "bmp", "gif", "jpg", "jpeg", "png",
            // word excel powerpoint
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "html", "htm", "txt", "wps",
            // 压缩文件
            "rar", "zip", "gz", "bz2",
            // 视频格式
            "mp4", "avi", "rmvb",
            // pdf
            "pdf"
    };

    // 危险文件类型黑名单
    public static final String[] DANGEROUS_EXTENSIONS = {
            // 执行文件
            "exe", "bat", "cmd", "com", "scr", "pif", "msi", "msp", "mst", "inf",
            "dll", "sys", "drv", "ocx",
            // 脚本文件
            "js", "jse", "vbs", "vbe", "wsf", "wsh", "ws", "hta",
            "asp", "aspx", "php", "jsp", "cgi", "pl", "py", "rb",
            "sh", "bash", "zsh", "csh", "awk",
            // 宏文档
            "docm", "dotm", "xlsm", "xltm", "xlam", "pptm", "potm", "ppam",
            "sldm", "mdb", "accdb"
    };

    public static String getExtension(String prefix)
    {
        switch (prefix)
        {
            case IMAGE_PNG:
                return "png";
            case IMAGE_JPG:
                return "jpg";
            case IMAGE_JPEG:
                return "jpeg";
            case IMAGE_BMP:
                return "bmp";
            case IMAGE_GIF:
                return "gif";
            default:
                return "";
        }
    }

    /**
     * 校验文件后缀是否在白名单内（忽略大小写）
     *
     * @param extension         文件后缀（不含"."）
     * @param allowedExtensions 允许的后缀白名单
     * @return true 在白名单内
     */
    public static boolean isAllowedExtension(String extension, String[] allowedExtensions)
    {
        if (StringUtils.isEmpty(extension))
        {
            return false;
        }
        String lowerExt = extension.toLowerCase();
        for (String allowed : allowedExtensions)
        {
            if (allowed.equalsIgnoreCase(lowerExt))
            {
                return true;
            }
        }
        return false;
    }
}
