package academy;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(value = 2)
@State(Scope.Benchmark)
public class StudentBenchmark {
    private Student student;

    private Method reflectMethod;

    private MethodHandle nameHandler;

    private Function<Student, String> lambda;

    @Setup
    public void setup() throws Throwable {
        student = new Student("nastya", 21);
        reflectMethod = Student.class.getMethod("name");

        MethodHandles.Lookup lookup = MethodHandles.lookup();
        nameHandler = lookup.findVirtual(Student.class, "name", MethodType.methodType(String.class));

        CallSite site = LambdaMetafactory.metafactory(
                lookup,
                "apply",
                MethodType.methodType(Function.class),
                MethodType.methodType(Object.class, Object.class),
                nameHandler,
                MethodType.methodType(String.class, Student.class));

        @SuppressWarnings("unchecked")
        Function<Student, String> function =
                (Function<Student, String>) site.getTarget().invokeExact();
        lambda = function;
    }

    @Benchmark
    public void directCall(Blackhole blackhole) {
        blackhole.consume(student.name());
    }

    @Benchmark
    public void reflectionCall(Blackhole blackhole) throws Exception {
        blackhole.consume((String) reflectMethod.invoke(student));
    }

    @Benchmark
    public void methodHandleCall(Blackhole blackhole) throws Throwable {
        blackhole.consume((String) nameHandler.invokeExact(student));
    }

    @Benchmark
    public void lambdaCall(Blackhole blackhole) {
        blackhole.consume(lambda.apply(student));
    }
}
