package io.khaminfo.askmore.config;

import com.dropbox.core.DbxRequestConfig;
import com.dropbox.core.v2.DbxClientV2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class DropBoxClient {
    @Value("${dropbox.token}")
    private String ACCESS_TOKEN;
    private DbxRequestConfig config = DbxRequestConfig.newBuilder("dropbox/ask-more").build();
    private DbxClientV2 client;

    @PostConstruct
    public void init() {
        config = DbxRequestConfig.newBuilder("dropbox/ask-more").build();
        client = new DbxClientV2(config, ACCESS_TOKEN);
    }

    public DbxClientV2 client() {
        return this.client;
    }
}
