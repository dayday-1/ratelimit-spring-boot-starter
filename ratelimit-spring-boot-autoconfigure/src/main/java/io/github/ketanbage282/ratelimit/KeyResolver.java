package io.github.ketanbage282.ratelimit;

import org.springframework.aop.support.AopUtils;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;

import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

public class KeyResolver {

    private final ExpressionParser parser = new SpelExpressionParser();
    private final ParameterNameDiscoverer names = new DefaultParameterNameDiscoverer();
    private final ConcurrentHashMap<String, Expression> cache = new ConcurrentHashMap<>();

    public String resolve(String expression, Method method, Object[] args, Object target) {
        Method m = AopUtils.getMostSpecificMethod(method, target.getClass());
        String base = m.getDeclaringClass().getSimpleName() + "." + m.getName();
        if (expression == null || expression.isBlank()) {
            return base;
        }
        var ctx = new MethodBasedEvaluationContext(target, m, args, names);
        Object value = cache.computeIfAbsent(expression, parser::parseExpression).getValue(ctx);
        return base + ":" + value;
    }
}