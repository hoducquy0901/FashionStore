package com.fashionstore.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.View;
import org.springframework.web.servlet.ViewResolver;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class VueShellViewResolver implements ViewResolver {

    private static final String VIEW_NAME = "vue-shell";
    @Override
    public View resolveViewName(String viewName, Locale locale) {
        return VIEW_NAME.equals(viewName) ? new VueShellView() : null;
    }

    private final class VueShellView implements View {

        @Override
        public String getContentType() {
            return "text/html;charset=UTF-8";
        }

        @Override
        public void render(Map<String, ?> model, HttpServletRequest request, HttpServletResponse response)
                throws IOException {
            Map<String, Object> pageData = new LinkedHashMap<>();
            model.forEach((key, value) -> {
                if (!key.startsWith("org.springframework.validation") && !key.equals("org.springframework.web.servlet.View")) {
                    pageData.put(key, safeValue(value, new IdentityHashMap<>(), 0));
                }
            });
            String json = toJson(pageData).replace("<", "\\u003c").replace(">", "\\u003e")
                    .replace("&", "\\u0026").replace("\u2028", "\\u2028").replace("\u2029", "\\u2029");
            response.setContentType(getContentType());
            response.getWriter().write("<!doctype html><html lang=\"vi\"><head><meta charset=\"UTF-8\">"
                    + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                    + "<title>FashionStore</title><link rel=\"stylesheet\" href=\"/css/style.css\">"
                    + "<link rel=\"stylesheet\" href=\"/vue/app.css\"></head><body>"
                    + "<script>window.__PAGE_DATA__=" + json + ";</script><div id=\"app\"></div>"
                    + "<script type=\"module\" src=\"/vue/app.js\"></script></body></html>");
        }

        private String toJson(Object value) {
            if (value == null) return "null";
            if (value instanceof String || value instanceof Character) return quote(String.valueOf(value));
            if (value instanceof Number || value instanceof Boolean) return String.valueOf(value);
            if (value instanceof Map<?, ?> map) {
                StringBuilder json = new StringBuilder("{");
                boolean first = true;
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (!first) json.append(',');
                    first = false;
                    json.append(quote(String.valueOf(entry.getKey()))).append(':').append(toJson(entry.getValue()));
                }
                return json.append('}').toString();
            }
            if (value instanceof Collection<?> collection) {
                StringBuilder json = new StringBuilder("[");
                boolean first = true;
                for (Object item : collection) {
                    if (!first) json.append(',');
                    first = false;
                    json.append(toJson(item));
                }
                return json.append(']').toString();
            }
            return quote(String.valueOf(value));
        }

        private String quote(String value) {
            StringBuilder json = new StringBuilder(value.length() + 2).append('"');
            for (int index = 0; index < value.length(); index++) {
                char character = value.charAt(index);
                switch (character) {
                    case '"' -> json.append("\\\"");
                    case '\\' -> json.append("\\\\");
                    case '\b' -> json.append("\\b");
                    case '\f' -> json.append("\\f");
                    case '\n' -> json.append("\\n");
                    case '\r' -> json.append("\\r");
                    case '\t' -> json.append("\\t");
                    default -> {
                        if (character < 0x20) json.append(String.format("\\u%04x", (int) character));
                        else json.append(character);
                    }
                }
            }
            return json.append('"').toString();
        }

        private Object safeValue(Object value, IdentityHashMap<Object, Boolean> path, int depth) {
            if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
                return value;
            }
            if (value instanceof org.springframework.security.web.csrf.CsrfToken csrfToken) {
                return Map.of("token", csrfToken.getToken(), "parameterName", csrfToken.getParameterName(),
                        "headerName", csrfToken.getHeaderName());
            }
            if (value instanceof Character || value instanceof Enum<?> || value instanceof TemporalAccessor
                    || value instanceof java.util.Date || value instanceof BigDecimal) {
                return value.toString();
            }
            if (value instanceof java.util.Optional<?> optional) {
                return safeValue(optional.orElse(null), path, depth + 1);
            }
            if (depth >= 6) {
                return null;
            }
            if (path.containsKey(value)) {
                return null;
            }
            path.put(value, Boolean.TRUE);
            try {
                if (value instanceof Map<?, ?> map) {
                    Map<String, Object> result = new LinkedHashMap<>();
                    map.forEach((key, item) -> {
                        String name = String.valueOf(key);
                        if (!sensitive(name)) result.put(name, safeValue(item, path, depth + 1));
                    });
                    return result;
                }
                if (value instanceof Collection<?> collection) {
                    Collection<Object> result = value instanceof java.util.Set<?> ? new java.util.LinkedHashSet<>()
                            : new ArrayList<>();
                    collection.forEach(item -> result.add(safeValue(item, path, depth + 1)));
                    return result;
                }
                if (value.getClass().isArray()) {
                    int length = Array.getLength(value);
                    Collection<Object> result = new ArrayList<>(length);
                    for (int index = 0; index < length; index++) {
                        result.add(safeValue(Array.get(value, index), path, depth + 1));
                    }
                    return result;
                }
                Map<String, Object> result = new LinkedHashMap<>();
                if (value.getClass().isRecord()) {
                    for (RecordComponent component : value.getClass().getRecordComponents()) {
                        if (sensitive(component.getName())) continue;
                        try {
                            result.put(component.getName(), safeValue(component.getAccessor().invoke(value), path,
                                    depth + 1));
                        } catch (ReflectiveOperationException | RuntimeException ignored) {
                            result.put(component.getName(), null);
                        }
                    }
                    return result;
                }
                for (PropertyDescriptor property : Introspector.getBeanInfo(value.getClass(), Object.class)
                        .getPropertyDescriptors()) {
                    String name = property.getName();
                    Method getter = property.getReadMethod();
                    if (getter == null || sensitive(name)) continue;
                    try {
                        result.put(name, safeValue(getter.invoke(value), path, depth + 1));
                    } catch (ReflectiveOperationException | RuntimeException ignored) {
                        result.put(name, null);
                    }
                }
                return result;
            } catch (Exception ignored) {
                return null;
            } finally {
                path.remove(value);
            }
        }

        private boolean sensitive(String property) {
            String name = property.toLowerCase(Locale.ROOT);
            return name.contains("password") || name.contains("secret") || name.equals("credential");
        }
    }
}
