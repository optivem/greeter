package com.mycompany.mygreeter.testkit.dsl.core.usecase;

import com.mycompany.mygreeter.testkit.channel.ChannelType;
import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.JsonPlaceholderDsl;
import com.mycompany.mygreeter.testkit.dsl.port.ChannelMode;
import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;
import com.optivem.testing.contexts.ChannelContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Closeable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class UseCaseDsl implements Closeable {
    private static final Logger log = LoggerFactory.getLogger(UseCaseDsl.class);
    private static final String STATIC_CHANNEL = ChannelType.API;

    private final UseCaseContext context;
    private final ChannelMode channelMode;
    private final Function<String, MyGreeterDriver> myGreeterDriverFactory;
    private final Supplier<JsonPlaceholderDriver> jsonPlaceholderDriverSupplier;

    private final Map<String, MyGreeterDsl> myGreeters = new HashMap<>();
    private JsonPlaceholderDriver jsonPlaceholderDriver;

    private JsonPlaceholderDsl jsonPlaceholder;

    public UseCaseDsl(ExternalSystemMode externalSystemMode,
                     ChannelMode channelMode,
                     Function<String, MyGreeterDriver> myGreeterDriverFactory,
                     Supplier<JsonPlaceholderDriver> jsonPlaceholderDriverSupplier) {
        this.context = new UseCaseContext(externalSystemMode);
        this.channelMode = channelMode;
        this.myGreeterDriverFactory = myGreeterDriverFactory;
        this.jsonPlaceholderDriverSupplier = jsonPlaceholderDriverSupplier;
    }

    @Override
    public void close() {
        myGreeters.values().forEach(Closer::close);

        if (jsonPlaceholder != null) {
            Closer.close(jsonPlaceholder);
        } else {
            Closer.close(jsonPlaceholderDriver);
        }
    }

    public MyGreeterDsl myGreeter(ChannelMode mode) {
        var channel = resolveMyGreeterChannel(mode);
        return getOrCreateMyGreeter(channel);
    }

    public MyGreeterDsl myGreeter() {
        return myGreeter(channelMode);
    }

    private MyGreeterDsl getOrCreateMyGreeter(String channel) {
        return myGreeters.computeIfAbsent(channel, ch -> {
            var driver = myGreeterDriverFactory.apply(ch);
            return new MyGreeterDsl(driver, context);
        });
    }

    private String resolveMyGreeterChannel(ChannelMode mode) {
        String channel = switch (mode) {
            case STATIC -> STATIC_CHANNEL;
            case DYNAMIC -> ChannelContext.get();
            default -> throw new IllegalStateException("Unknown channel mode: " + mode);
        };
        log.info("[ChannelMode] mode={} → channel={}", mode, channel);
        return channel;
    }

    public JsonPlaceholderDsl jsonPlaceholder() {
        return getOrCreate(jsonPlaceholder, () -> {
            jsonPlaceholderDriver = getOrCreate(jsonPlaceholderDriver, jsonPlaceholderDriverSupplier);
            jsonPlaceholder = new JsonPlaceholderDsl(jsonPlaceholderDriver, context);
            return jsonPlaceholder;
        });
    }

    private static <T> T getOrCreate(T instance, Supplier<T> supplier) {
        return instance != null ? instance : supplier.get();
    }
}
