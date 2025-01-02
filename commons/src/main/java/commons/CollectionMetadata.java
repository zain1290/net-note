package commons;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

public class CollectionMetadata implements Serializable {
    private String localName;
    private String serverName;
    private String serverAddress;
    private boolean isDefault;

    @SuppressWarnings("unused")
    public CollectionMetadata(){}

    public CollectionMetadata(String localName, String serverAddress, String serverName){
        this.localName = localName;
        this.serverAddress = serverAddress;
        this.serverName = serverName;
        this.isDefault = false;
    }

    public String getLocalName() {
        return localName;
    }

    public String getServerName() {
        return serverName;
    }

    public String getServerAddress() {
        return serverAddress;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setLocalName(String localName) {
        this.localName = localName;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
