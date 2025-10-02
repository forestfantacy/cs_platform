package tech.yummy.chatbot.base;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

/**
 * Controller层集成测试基类
 *
 * 使用 @WebMvcTest 进行轻量级Controller测试:
 * - 只加载指定的Controller
 * - Mock所有依赖的Service
 * - 使用MockMvc模拟HTTP请求
 * - 不启动完整的Spring容器
 *
 * 优势:
 * 1. 启动速度快
 * 2. 测试隔离性好
 * 3. 只测试Controller层逻辑
 *
 * 使用示例:
 * <pre>
 * @WebMvcTest(MyController.class)
 * public class MyControllerTest extends BaseControllerTest {
 *
 *     @MockBean
 *     private MyService myService;
 *
 *     @Test
 *     public void testApi() throws Exception {
 *         when(myService.method()).thenReturn(data);
 *
 *         mockMvc.perform(get("/api/path"))
 *             .andExpect(status().isOk())
 *             .andExpect(jsonPath("$.field").value("value"));
 *     }
 * }
 * </pre>
 */
public abstract class BaseControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    /**
     * 打印请求响应详情 (调试用)
     */
    protected ResultActions printResponse(ResultActions resultActions) throws Exception {
        return resultActions.andDo(print());
    }

    /**
     * 将对象转换为JSON字符串
     */
    protected String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }
}
