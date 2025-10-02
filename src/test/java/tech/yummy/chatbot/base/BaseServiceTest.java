package tech.yummy.chatbot.base;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Service层单元测试基类
 *
 * 使用方式:
 * 1. 继承此类
 * 2. 使用 @Mock 注解声明依赖的DAO和Service
 * 3. 使用 @InjectMocks 注解声明被测试的Service实现类
 * 4. 在测试方法中使用 when().thenReturn() 设置Mock行为
 * 5. 使用 verify() 验证方法调用
 *
 * 示例:
 * <pre>
 * public class MyServiceTest extends BaseServiceTest {
 *     @Mock
 *     private MyDao myDao;
 *
 *     @InjectMocks
 *     private MyServiceImpl myService;
 *
 *     @Test
 *     public void testMyMethod() {
 *         when(myDao.select(anyLong())).thenReturn(mockData);
 *         MyResult result = myService.myMethod(1L);
 *         assertNotNull(result);
 *         verify(myDao, times(1)).select(1L);
 *     }
 * }
 * </pre>
 */
@ExtendWith(MockitoExtension.class)
public abstract class BaseServiceTest {

    /**
     * 验证异常消息包含指定文本
     */
    protected void assertExceptionMessage(Exception e, String expectedMessage) {
        if (e.getMessage() == null || !e.getMessage().contains(expectedMessage)) {
            throw new AssertionError(
                String.format("期望异常消息包含 '%s', 实际: '%s'",
                    expectedMessage, e.getMessage())
            );
        }
    }
}
