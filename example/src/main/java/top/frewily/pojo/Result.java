package top.frewily.pojo;


import lombok.Data;

/**
 * 后端统一返回结果
 */

@Data
public class Result {
    private Integer code; //编码：200成功，0为失败
    private Object data; //数据
    private String msg; //错误信息

    public static Result success() {
        Result result = new Result();
        result.code = 200;
        result.msg = "success";
        return result;
    }

    public static Result success(Object object) {
        Result result = new Result();
        result.data = object;
        result.code = 200;
        result.msg = "success";
        return result;
    }

    public static Result error(String msg) {
        Result result = new Result();
        result.msg = msg;
        result.code = 0;
        return result;
    }

    public static Result warn(String msg) {
        Result result = new Result();
        result.msg = msg;
        result.code = 200; // 仍视为成功操作
        return result;
    }
}
