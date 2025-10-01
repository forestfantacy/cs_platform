package tech.yummy.chatbot.common;

/**
 * @author wei22.wang
 * 创建日期: 2025/10/1 15:26
 */
public class BizException extends RuntimeException {

    public BizException(String errMsg) {
        super(errMsg);
    }
}
