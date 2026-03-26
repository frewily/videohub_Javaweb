package top.frewily.utils;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data//添加getter和setter方法
@Component//添加到Spring容器中
@ConfigurationProperties(prefix = "aliyun.oss")//添加属性前缀
public class AliyunOSSProperties {
    private String endpoint;
    private String bucketName;
    private String region;
}
