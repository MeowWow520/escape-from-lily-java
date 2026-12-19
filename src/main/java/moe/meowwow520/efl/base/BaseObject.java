// ------------------------------------------------------------
// moe.meowwow520.efl.base.Object
// 由 MeowWow520 在 2026-12-14 21:59 创建
//
// 类 Object
// 描述: 基类，所有类应继承此类
// ------------------------------------------------------------

package moe.meowwow520.efl.base;

import lombok.Getter;
import moe.meowwow520.efl.core.ApplicationContext;
import moe.meowwow520.efl.window.Window;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.Instant;
import java.util.*;

@Getter
public class BaseObject {
    // log4j2 logger TODO: 设置更加全面的日志系统
    protected final Logger LOGGER =
            LogManager.getLogger(getClass());

    private final UUID uuid = UUID.randomUUID();
    private String name;
    private String description;
    private final Instant createdTime = Instant.now();
    private ApplicationContext context;
    private BaseObject parent;
    private final List<BaseObject> children = new ArrayList<>();


    // Get class name
    public final String getTypeName() {
        return getClass().getSimpleName();
    }
    public final String getFullTypeName() {
        return getClass().getName();
    }
    public final boolean isType(Class<?> type) {
        return type.isInstance(type);
    }
    public final boolean isExactType(Class<?> type) {
        return getClass() == type;
    }



    // Metadata
    private final Map<String, Object> metadata =
            new HashMap<>();

    public void setMetadata(String key, Object value) {
        metadata.put(
                Objects.requireNonNull(key),
                Objects.requireNonNull(value)
        );
    }
    public Object getMetadata(String key) {
        return metadata.get(key);
    }
    public <T> Optional<T> getMetadata(
            String key, Class<T> type
    ) { Object value = metadata.get(key);
        if (type.isInstance(value))
            return Optional.of(type.cast(value));
        return Optional.empty();
    }
    public boolean hasMetadata(String key) {
        return metadata.containsKey(key);
    }
    public Object removeMetadata(String key) {
        return metadata.remove(key);
    }
    public Map<String, Object> getAllMetadata() {
        return Map.copyOf(metadata);
    }
    public void clearMetadata() {
        metadata.clear();
    }
    public int getMetadataCount() {
        return metadata.size();
    }



    // Tags
    private final Set<String> tags = new HashSet<>();

    public final void addTag(String tag) {
        tags.add(Objects.requireNonNull(tag));
    }
    public final void removeTag(String tag) {
        tags.remove(tag);
    }
    public final void addTags(String... tags) {
        for (String tag : tags) {
            addTag(tag);
        }
    }
    public final void removeTags(String... tags) {
        for (String tag : tags) {
            removeTag(tag);
        }
    }
    public final boolean hasTag(String tag) {
        return tags.contains(tag);
    }
    public final boolean hasAllTags(String... tags) {
        return Arrays.stream(tags)
                .allMatch(this::hasTag);
    }
    public final boolean hasAnyTag(String... tags) {
        return Arrays.stream(tags)
                .anyMatch(this::hasTag);
    }
    public final Set<String> getTags() {
        return Set.copyOf(tags);
    }
    public final int getTagCount() {
        return tags.size();
    }
    public final void clearTags() {
        tags.clear();
    }



    // Observable
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    public final void addPropertyChangeListener(
            PropertyChangeListener listener
    ) { changes.addPropertyChangeListener(listener); }
    public final void addPropertyChangeListener(
            String propertyName,
            PropertyChangeListener listener
    ) {
        changes.addPropertyChangeListener(
                propertyName, listener
        );
    }
    public final void removePropertyChangeListener(
            PropertyChangeListener listener
    ) { changes.removePropertyChangeListener(listener); }
    public final void removePropertyChangeListener(
            String propertyName,
            PropertyChangeListener listener
    ) {
        changes.removePropertyChangeListener(
                propertyName, listener
        );
    }
    public final PropertyChangeListener[]
    getPropertyChangeListeners() {
        return changes.getPropertyChangeListeners();
    }
    public final PropertyChangeListener[]
    getPropertyChangeListeners(String propertyName) {
        return changes.getPropertyChangeListeners(
                propertyName
        );
    }
    public final boolean hasPropertyChangeListeners(
            String propertyName
    ) { return changes.hasListeners(propertyName); }
    protected final void firePropertyChange(
            String propertyName,
            Object oldValue,
            Object newValue
    ) {
        changes.firePropertyChange(
                propertyName,
                oldValue,
                newValue
        );
    }

    public final void attachContext(ApplicationContext context) {
        Objects.requireNonNull(context, "context");
        ApplicationContext inherited = parent == null ? null : parent.getContext();
        if (inherited != null && inherited != context) {
            throw new IllegalStateException("Parent belongs to another context");
        }
        requireCompatibleContext(context);
        this.context = context;
    }

    // 子对象默认继承父对象的 Context，不需要逐个绑定。
    public final ApplicationContext getContext() {
        return context != null ? context : parent == null ? null : parent.getContext();
    }

    protected final ApplicationContext context() {
        ApplicationContext result = getContext();
        if (result == null) {
            throw new IllegalStateException("Object has no application context");
        }
        return result;
    }

    public final void addChild(BaseObject child) {
        Objects.requireNonNull(child, "child");
        if (child instanceof Window) {
            throw new IllegalArgumentException("A window must be an object-tree root");
        }
        for (BaseObject ancestor = this; ancestor != null; ancestor = ancestor.parent) {
            if (ancestor == child) {
                throw new IllegalArgumentException("Object hierarchy cannot contain cycles");
            }
        }
        ApplicationContext target = getContext();
        if (target != null) {
            child.requireCompatibleContext(target);
        }
        if (child.parent == this) return;
        if (child.parent != null) child.parent.children.remove(child);
        child.parent = this;
        children.add(child);
    }

    public final void removeChild(BaseObject child) {
        if (children.remove(Objects.requireNonNull(child, "child"))) {
            child.parent = null;
        }
    }

    public final List<BaseObject> getChildren() {
        return List.copyOf(children);
    }

    public final Window getWindow() {
        for (BaseObject current = this; current != null; current = current.parent) {
            if (current instanceof Window window) return window;
        }
        throw new IllegalStateException("Object does not belong to a window");
    }

    private void requireCompatibleContext(ApplicationContext expected) {
        if (context != null && context != expected) {
            throw new IllegalStateException("Object belongs to another context");
        }
        for (BaseObject child : children) child.requireCompatibleContext(expected);
    }
}
