package com.fushenglu.game.component.redis.cache.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fushenglu.game.component.redis.cache.RedisCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Redis 缓存实现类
 *
 * @author MaxHang
 */
@Component
//@ConditionalOnMissingBean(value = RedisCache.class)
@RequiredArgsConstructor
@Slf4j
public class RedisCacheImpl implements RedisCache {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

//    private final RedisMessageListenerContainer messageListenerContainer;

//    private final Map<String, MessageListenerAdapter> listenerAdapterMap = new ConcurrentHashMap<>();

    /**
     * 将数据存入缓存
     *
     * @param key   缓存键
     * @param value 缓存值 (必须是可序列化的对象)
     */
    @Override
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 将数据存入缓存，并设置过期时间
     *
     * @param key      缓存键
     * @param value    缓存值 (必须是可序列化的对象)
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位
     */
    @Override
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    /**
     * 根据键获取缓存值
     *
     * @param key   缓存键
     * @param clazz 值的类型Class对象
     * @return 一个包含值的Optional，如果键不存在则为空
     */
    @Override
    public <T> Optional<T> get(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            return Optional.empty();
        }
        // 由于RedisTemplate配置了GenericJackson2JsonRedisSerializer，
        // 取出的对象通常是LinkedHashMap类型，需要手动转换。
        try {
            T result = objectMapper.convertValue(value, clazz);
            return Optional.of(result);
        } catch (IllegalArgumentException e) {
            log.error("缓存值类型转换失败, Key: {}, TargetType: {}", key, clazz.getName(), e);
            return Optional.empty();
        }
    }

    /**
     * 根据键获取缓存的字符串值。
     * 对应 Redis 命令: GET
     *
     * @param key 缓存键
     * @return 一个包含字符串值的Optional，如果键不存在则为空
     */
    @Override
    public Optional<String> get(String key) {
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? Optional.of(String.valueOf(value)) : Optional.empty();
    }

    /**
     * 根据键删除缓存
     *
     * @param key 缓存键
     * @return 如果删除成功返回true，否则返回false
     */
    @Override
    public boolean delete(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }

    /**
     * 设置缓存的过期时间
     *
     * @param key      缓存键
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位
     * @return 如果设置成功返回true，否则返回false
     */
    @Override
    public boolean expire(String key, long timeout, TimeUnit timeUnit) {
        return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, timeUnit));
    }

    /**
     * 获取缓存键的剩余过期时间
     *
     * @param key      缓存键
     * @param timeUnit 返回时间的单位
     * @return 剩余过期时间，如果键不存在返回-2，如果键存在但没有设置过期时间返回-1
     */
    @Override
    public long getExpire(String key, TimeUnit timeUnit) {
        return redisTemplate.getExpire(key, timeUnit); // -2表示键不存在，符合接口约定
    }

    @Override
    public Set<String> scan(String pattern) {
        Set<String> keys = new HashSet<>();

        // 使用SCAN命令替代KEYS命令
        Cursor<String> cursor = redisTemplate.scan(
                ScanOptions.scanOptions()
                        .match(pattern)  // 设置匹配模式，如"xxx.*"
                        .count(1000)     // 每次扫描的数量，可根据实际情况调整
                        .build()
        );

        try {
            while (cursor.hasNext()) {
                keys.add(cursor.next());
            }
        } finally {
            if (cursor != null) {
                try {
                    cursor.close();  // 关闭游标，释放资源
                } catch (Exception e) {
                    // 处理关闭异常
                }
            }
        }

        return keys;
    }

    // =======================================================================
    // ======================== Hash (哈希) 操作实现 =========================
    // =======================================================================

    @Override
    public <T> void hSet(String key, String field, T value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    @Override
    public <T> void hSet(String key, String field, T value, long timeout, TimeUnit timeUnit) {
        // 使用SessionCallback确保操作在同一连接中执行
        redisTemplate.execute(new SessionCallback<Object>() {
            @Override
            public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException {
                // 开启事务支持（pipeline模式）
                operations.multi();
                // 执行哈希表设置操作
                operations.opsForHash().put((K) key, field, value);
                // 执行过期时间设置操作
                operations.expire((K) key, timeout, timeUnit);
                // 提交执行所有命令
                operations.exec();
                return null;
            }
        });
//        // 使用原子性操作：先设置hash值，再设置过期时间
//        redisTemplate.opsForHash().put(key, field, value);
//        redisTemplate.expire(key, timeout, timeUnit);
    }

    @Override
    public void hMSet(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    @Override
    public void hMSet(String key, Map<String, Object> map, long timeout, TimeUnit timeUnit) {
        // 使用SessionCallback确保操作在同一连接中执行
        redisTemplate.execute(new SessionCallback<Object>() {
            @Override
            public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException {
                // 开启事务支持（pipeline模式）
                operations.multi();
                // 执行哈希表设置操作
                operations.opsForHash().putAll((K) key, map);
                // 执行过期时间设置操作
                operations.expire((K) key, timeout, timeUnit);
                // 提交执行所有命令
                operations.exec();
                return null;
            }
        });
//        // 使用原子性操作：先设置hash值，再设置过期时间
//        redisTemplate.opsForHash().putAll(key, map);
//        redisTemplate.expire(key, timeout, timeUnit);
    }

    @Override
    public <T> Optional<T> hGet(String key, String field, Class<T> clazz) {
        Object value = redisTemplate.opsForHash().get(key, field);
        if (value == null) {
            return Optional.empty();
        }
        try {
            T result = objectMapper.convertValue(value, clazz);
            return Optional.of(result);
        } catch (IllegalArgumentException e) {
            log.error("Hash值类型转换失败, Key: {}, Field: {}, TargetType: {}", key, field, clazz.getName(), e);
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> hGet(String key, String field) {
        Object value = redisTemplate.opsForHash().get(key, field);
        return value != null ? Optional.of(String.valueOf(value)) : Optional.empty();
    }

    @Override
    public <T> Map<String, T> hGetAll(String key, Class<T> clazz) {
        Map<Object, Object> rawMap = redisTemplate.opsForHash().entries(key);
        return rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> String.valueOf(entry.getKey()),
                        entry -> objectMapper.convertValue(entry.getValue(), clazz)
                ));
    }

    @Override
    public Map<String, String> hGetAll(String key) {
        Map<Object, Object> rawMap = redisTemplate.opsForHash().entries(key);
        return rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> String.valueOf(entry.getKey()),
                        entry -> String.valueOf(entry.getValue())
                ));
    }

    @Override
    public Map<String, Object> hGetAllAsObject(String key) {
        Map<Object, Object> rawMap = redisTemplate.opsForHash().entries(key);
        return rawMap.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> String.valueOf(entry.getKey()),
                        entry -> entry.getValue()
                ));
    }

    @Override
    public <T> List<T> hMGet(String key, List<String> fields, Class<T> clazz) {
        List<Object> objectFields = fields.stream()
                .map(field -> (Object) field)
                .collect(Collectors.toList());
        List<Object> values = redisTemplate.opsForHash().multiGet(key, objectFields);
        return values.stream()
                .map(value -> value != null ? objectMapper.convertValue(value, clazz) : null)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> hMGet(String key, List<String> fields) {
        List<Object> objectFields = fields.stream()
                .map(field -> (Object) field)
                .collect(Collectors.toList());
        List<Object> values = redisTemplate.opsForHash().multiGet(key, objectFields);
        return values.stream()
                .map(value -> value != null ? String.valueOf(value) : null)
                .collect(Collectors.toList());
    }

    @Override
    public long hDel(String key, String... fields) {
        return redisTemplate.opsForHash().delete(key, (Object[]) fields);
    }

    @Override
    public boolean hExists(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }

    @Override
    public long hLen(String key) {
        return redisTemplate.opsForHash().size(key);
    }

    @Override
    public long hIncrBy(String key, String field, long increment) {
//        return redisTemplate.opsForHash().increment(key, field, increment);
        // 使用 stringRedisTemplate.opsForHash().increment()
        // 这样可以绕过 redisTemplate 中配置的 GenericJackson2JsonRedisSerializer，
        // 确保 field 的值是以纯字符串数字形式存储和读取，从而避免 ERR hash value is not an integer.
        return stringRedisTemplate.opsForHash().increment(key, field, increment);
    }

    // =======================================================================
    // ======================== Set (集合) 操作实现 ===========================
    // =======================================================================

    @Override
    @SafeVarargs
    public final <T> long sAdd(String key, T... members) {
        return redisTemplate.opsForSet().add(key, (Object[]) members);
    }

    @Override
    @SafeVarargs
    public final <T> long sRem(String key, T... members) {
        return redisTemplate.opsForSet().remove(key, (Object[]) members);
    }

    @Override
    public <T> Set<T> sMembers(String key, Class<T> clazz) {
        Set<Object> rawSet = redisTemplate.opsForSet().members(key);
        if (rawSet == null) {
            return Set.of();
        }
        return rawSet.stream()
                .map(obj -> objectMapper.convertValue(obj, clazz))
                .collect(Collectors.toSet());
    }

    @Override
    public boolean sIsMember(String key, Object member) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, member));
    }

    @Override
    public long sCard(String key) {
        return redisTemplate.opsForSet().size(key);
    }

    @Override
    public <T> Optional<T> sPop(String key, Class<T> clazz) {
        Object member = redisTemplate.opsForSet().pop(key);
        if (member == null) {
            return Optional.empty();
        }
        return Optional.of(objectMapper.convertValue(member, clazz));
    }

    @Override
    public <T> Optional<T> sRandMember(String key, Class<T> clazz) {
        Object member = redisTemplate.opsForSet().randomMember(key);
        if (member == null) {
            return Optional.empty();
        }
        return Optional.of(objectMapper.convertValue(member, clazz));
    }

    @Override
    public <T> Set<T> sInter(Class<T> clazz, String... keys) {
        if (keys.length < 2) {
            return Set.of();
        }
        String key = keys[0];
        String[] otherKeys = new String[keys.length - 1];
        System.arraycopy(keys, 1, otherKeys, 0, keys.length - 1);

        Set<Object> rawSet = redisTemplate.opsForSet().intersect(key, List.of(otherKeys));
        if (rawSet == null) {
            return Set.of();
        }
        return rawSet.stream()
                .map(obj -> objectMapper.convertValue(obj, clazz))
                .collect(Collectors.toSet());
    }

    @Override
    public <T> Set<T> sUnion(Class<T> clazz, String... keys) {
        if (keys.length < 2) {
            return Set.of();
        }
        String key = keys[0];
        String[] otherKeys = new String[keys.length - 1];
        System.arraycopy(keys, 1, otherKeys, 0, keys.length - 1);

        Set<Object> rawSet = redisTemplate.opsForSet().union(key, List.of(otherKeys));
        if (rawSet == null) {
            return Set.of();
        }
        return rawSet.stream()
                .map(obj -> objectMapper.convertValue(obj, clazz))
                .collect(Collectors.toSet());
    }

    @Override
    public <T> Set<T> sDiff(Class<T> clazz, String... keys) {
        if (keys.length < 2) {
            return Set.of();
        }
        String key = keys[0];
        String[] otherKeys = new String[keys.length - 1];
        System.arraycopy(keys, 1, otherKeys, 0, keys.length - 1);

        Set<Object> rawSet = redisTemplate.opsForSet().difference(key, List.of(otherKeys));
        if (rawSet == null) {
            return Set.of();
        }
        return rawSet.stream()
                .map(obj -> objectMapper.convertValue(obj, clazz))
                .collect(Collectors.toSet());
    }

    // =======================================================================
    // ======================== List (列表) 操作实现 ==========================
    // =======================================================================

    @Override
    @SafeVarargs
    public final <T> long lPush(String key, T... values) {
        return redisTemplate.opsForList().leftPushAll(key, (Object[]) values);
    }

    @Override
    @SafeVarargs
    public final <T> long rPush(String key, T... values) {
        return redisTemplate.opsForList().rightPushAll(key, (Object[]) values);
    }

    @Override
    public <T> Optional<T> lPop(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForList().leftPop(key);
        if (value == null) {
            return Optional.empty();
        }
        return Optional.of(objectMapper.convertValue(value, clazz));
    }

    @Override
    public <T> Optional<T> rPop(String key, Class<T> clazz) {
        Object value = redisTemplate.opsForList().rightPop(key);
        if (value == null) {
            return Optional.empty();
        }
        return Optional.of(objectMapper.convertValue(value, clazz));
    }

    @Override
    public long lLen(String key) {
        return redisTemplate.opsForList().size(key);
    }

    @Override
    public <T> Optional<T> lIndex(String key, long index, Class<T> clazz) {
        Object value = redisTemplate.opsForList().index(key, index);
        if (value == null) {
            return Optional.empty();
        }
        return Optional.of(objectMapper.convertValue(value, clazz));
    }

    @Override
    public <T> List<T> lRange(String key, long start, long end, Class<T> clazz) {
        List<Object> rawList = redisTemplate.opsForList().range(key, start, end);
        if (rawList == null) {
            return List.of();
        }
        return rawList.stream()
                .map(obj -> obj != null ? objectMapper.convertValue(obj, clazz) : null)
                .collect(Collectors.toList());
    }

    @Override
    public <T> void lSet(String key, long index, T value) {
        redisTemplate.opsForList().set(key, index, value);
    }

    @Override
    public <T> long lRem(String key, long count, T value) {
        return redisTemplate.opsForList().remove(key, count, value);
    }

    @Override
    public void lTrim(String key, long start, long end) {
        redisTemplate.opsForList().trim(key, start, end);
    }

    @Override
    public <T> long lInsert(String key, boolean before, T pivot, T value) {
        if (before) {
            return redisTemplate.opsForList().leftPush(key, pivot, value);
        } else {
            return redisTemplate.opsForList().rightPush(key, pivot, value);
        }
    }

    // =======================================================================
    // ====================== Pub/Sub (发布/订阅) 操作实现 ===================
    // =======================================================================

    @Override
    public long publish(String channel, String message) {
        return stringRedisTemplate.convertAndSend(channel, message);
    }

    @Override
    public <T> long publishObject(String channel, T message) {
        try {
            String jsonMessage = objectMapper.writeValueAsString(message);
            return stringRedisTemplate.convertAndSend(channel, jsonMessage);
        } catch (Exception e) {
            log.error("发布对象消息失败, channel: {}, message: {}", channel, message, e);
            throw new RuntimeException("发布对象消息失败", e);
        }
    }

//    @Override
//    public void subscribe(MessageListener messageListener, String... channels) {
//        for (String channel : channels) {
//            MessageListenerAdapter adapter = new MessageListenerAdapter(new Object() {
//                public void handleMessage(String message) {
//                    messageListener.onMessage(channel, message);
//                }
//            });
//            adapter.setSerializer(stringRedisTemplate.getStringSerializer());
//
//            messageListenerContainer.addMessageListener(adapter, new ChannelTopic(channel));
//            listenerAdapterMap.put(channel, adapter);
//        }
//    }
//
//    @Override
//    public void pSubscribe(MessageListener messageListener, String... patterns) {
//        for (String pattern : patterns) {
//            MessageListenerAdapter adapter = new MessageListenerAdapter(new Object() {
//                public void handleMessage(String message, String channel) {
//                    messageListener.onPatternMessage(pattern, channel, message);
//                }
//            });
//            adapter.setSerializer(stringRedisTemplate.getStringSerializer());
//
//            messageListenerContainer.addMessageListener(adapter, new PatternTopic(pattern));
//            listenerAdapterMap.put(pattern, adapter);
//        }
//    }
//
//    @Override
//    public void unsubscribe(String... channels) {
//        if (channels.length == 0) {
//            // 取消所有订阅
//            Set<String> channelKeys = listenerAdapterMap.keySet().stream()
//                    .filter(key -> !key.contains("*") && !key.contains("?"))
//                    .collect(Collectors.toSet());
//
//            for (String channel : channelKeys) {
//                MessageListenerAdapter adapter = listenerAdapterMap.remove(channel);
//                if (adapter != null) {
//                    messageListenerContainer.removeMessageListener(adapter, new ChannelTopic(channel));
//                }
//            }
//        } else {
//            for (String channel : channels) {
//                MessageListenerAdapter adapter = listenerAdapterMap.remove(channel);
//                if (adapter != null) {
//                    messageListenerContainer.removeMessageListener(adapter, new ChannelTopic(channel));
//                }
//            }
//        }
//    }
//
//    @Override
//    public void pUnsubscribe(String... patterns) {
//        if (patterns.length == 0) {
//            // 取消所有模式订阅
//            Set<String> patternKeys = listenerAdapterMap.keySet().stream()
//                    .filter(key -> key.contains("*") || key.contains("?"))
//                    .collect(Collectors.toSet());
//
//            for (String pattern : patternKeys) {
//                MessageListenerAdapter adapter = listenerAdapterMap.remove(pattern);
//                if (adapter != null) {
//                    messageListenerContainer.removeMessageListener(adapter, new PatternTopic(pattern));
//                }
//            }
//        } else {
//            for (String pattern : patterns) {
//                MessageListenerAdapter adapter = listenerAdapterMap.remove(pattern);
//                if (adapter != null) {
//                    messageListenerContainer.removeMessageListener(adapter, new PatternTopic(pattern));
//                }
//            }
//        }
//    }

    //    // =======================================================================
//    // ======================= 泛型兼容操作实现 ==============================
//    // =======================================================================
//
//    @Override
//    @SafeVarargs
//    public final <T> long setAdd(String key, T... members) {
//        return redisTemplate.opsForSet().add(key, (Object[]) members);
//    }
//
//    @Override
//    public <T> Set<T> setMembers(String key, Class<T> clazz) {
//        Set<Object> rawSet = redisTemplate.opsForSet().members(key);
//        if (rawSet == null) {
//            return Set.of();
//        }
//        return rawSet.stream()
//                .map(obj -> objectMapper.convertValue(obj, clazz))
//                .collect(Collectors.toSet());
//    }
//
//    @Override
//    @SafeVarargs
//    public final <T> long listLeftPush(String key, T... values) {
//        return redisTemplate.opsForList().leftPushAll(key, (Object[]) values);
//    }
//
//    @Override
//    @SafeVarargs
//    public final <T> long listRightPush(String key, T... values) {
//        return redisTemplate.opsForList().rightPushAll(key, (Object[]) values);
//    }
//
//    @Override
//    public <T> List<T> listRange(String key, long start, long end, Class<T> clazz) {
//        List<Object> rawList = redisTemplate.opsForList().range(key, start, end);
//        if (rawList == null) {
//            return List.of();
//        }
//        return rawList.stream()
//                .map(obj -> obj != null ? objectMapper.convertValue(obj, clazz) : null)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    public <T> Optional<T> listIndex(String key, long index, Class<T> clazz) {
//        Object value = redisTemplate.opsForList().index(key, index);
//        if (value == null) {
//            return Optional.empty();
//        }
//        return Optional.of(objectMapper.convertValue(value, clazz));
//    }
//
//    @Override
//    public <T> Optional<T> listLeftPop(String key, Class<T> clazz) {
//        Object value = redisTemplate.opsForList().leftPop(key);
//        if (value == null) {
//            return Optional.empty();
//        }
//        return Optional.of(objectMapper.convertValue(value, clazz));
//    }
//
//    @Override
//    public <T> Optional<T> listRightPop(String key, Class<T> clazz) {
//        Object value = redisTemplate.opsForList().rightPop(key);
//        if (value == null) {
//            return Optional.empty();
//        }
//        return Optional.of(objectMapper.convertValue(value, clazz));
//    }
}
