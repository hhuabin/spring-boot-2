# 一、版本说明

1.   `JDK` 使用 `JDK8`
2.   `Maven` 使用 `Maven3.8.6`



# 二、项目结构说明

1.   `modules` 下面**分不同的业务模块**，不同的业务模块有自己的 `controller`、`service`、`dao` 模块

2.   登录使用`JWT`，使用 `WebMvcConfig` 对接口进行拦截校验 `token`，`Controller` 中可以使用 `@IgnoreAuth` 注解跳过登录拦截

3.   接口有 **公共请求参数**、**公共返回参数**，放在 `common.request`、`common.response` 中

4.   日志：接口的参数、响应在 `ApiLogAspect.class` 切面中配置

5.   全局错误处理 `GlobalExceptionHandler`，接收到错误会以 `BaseResponse` 的形式向前端返回

     公共自定义异常 `BusinessException`，业务代码中可以抛出自定义异常，被全局异常处理捕获

