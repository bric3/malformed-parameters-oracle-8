import io.github.bric3.OuterClass;
import io.github.bric3.Reproducer;
import io.github.bric3.Second;
import net.bytebuddy.ByteBuddy;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.util.Arrays;

public class ShouldNotRaiseMalformedParametersExTest {
    private final Method runnerRunner_accept = Reproducer.DefaultRunnableConsumer.class.getDeclaredMethod("accept", Object.class);

    // fun trick to avoid try/catch in field initialization
    public ShouldNotRaiseMalformedParametersExTest() throws NoSuchMethodException {
    }

    @Test
    void should_not_fail_when_calling_get_parameters() {
        System.out.println(Arrays.toString(runnerRunner_accept.getParameters()));
    }

    @Test
    void with_bb_redefine() {
        new ByteBuddy().redefine(Reproducer.DefaultRunnableConsumer.class);
        // Usually followed by code like this:
        //   .make().load(Reproducer.DefaultRunnableConsumer.class.getClassLoader()).getLoaded();
    }

    @Test
    void test_JDK8341145_reproducer() {
        OuterClass.InnerClass.class.getConstructors()[0].getParameters();
    }

    @Test
    void test_JDK8058322_reproducer() throws NoSuchMethodException {
        Second.class.getMethod("method", int.class).getParameters();
    }
}
