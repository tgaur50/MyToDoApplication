package com.spring.projects.MyToDoListApp.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.bson.types.ObjectId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class ObjectIdJacksonConfig {

    /*@Bean
    public Module objectIdModule() {
        SimpleModule module = new SimpleModule();
        // Serialize ObjectId as hex string
        module.addSerializer(ObjectId.class, new ToStringSerializer());
        // Deserialize ObjectId from hex string
        module.addDeserializer(ObjectId.class, new JsonDeserializer<ObjectId>() {
            @Override
            public ObjectId deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                return new ObjectId(p.getValueAsString());
            }
        });
        return module;
    }*/
}
