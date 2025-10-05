package com.fushenglu.game.component.redis.cache;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 顶级通用缓存操作接口
 * 提供最基础的、与业务无关的Key-Value缓存能力。
 * @author MaxHang
 */
public interface RedisCache {
    // =======================================================================
    // ======================== String (键值对) 操作 =========================
    // =======================================================================

    /**
     * 将对象序列化后存入缓存。
     * 对应 Redis 命令: SET
     *
     * @param key   缓存键
     * @param value 缓存值 (将被序���化)
     */
    void set(String key, Object value);

    /**
     * 将对象序列化后存入缓存，并设置过期时间。
     * 对应 Redis 命令: SETEX
     *
     * @param key      缓存键
     * @param value    缓存值 (将被序列化)
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位
     */
    void set(String key, Object value, long timeout, TimeUnit timeUnit);

    /**
     * 根据键获取缓存值并反序列化为指定类型的对象。
     * 对应 Redis 命令: GET
     *
     * @param key   缓存键
     * @param clazz 值的类型Class对象
     * @param <T>   值的类型
     * @return 一个包含值的Optional，如果键不存在则为空
     */
    <T> Optional<T> get(String key, Class<T> clazz);

    /**
     * 根据键获取缓存的字符串值。
     * 对应 Redis 命令: GET
     *
     * @param key 缓存键
     * @return 一个包含字符串值的Optional，如果键不存在则为空
     */
    Optional<String> get(String key);

    /**
     * 根据键删除缓存。
     * 对应 Redis 命令: DEL
     *
     * @param key 缓存键
     * @return 如果删除成功返回true，否则返回false
     */
    boolean delete(String key);

    /**
     * 设置缓存的过期时间。
     * 对应 Redis 命令: EXPIRE
     *
     * @param key      缓存键
     * @param timeout  过期时间数值
     * @param timeUnit 过期时间单位
     * @return 如果设置成功返回true，否则返回false
     */
    boolean expire(String key, long timeout, TimeUnit timeUnit);

    /**
     * 获取缓存键的剩余过期时间。
     * 对应 Redis 命令: TTL
     *
     * @param key      缓存键
     * @param timeUnit 返回时间的单位
     * @return 剩余过期时间，如果键不存在返回-2，如果键存在但没有设置过期时间返回-1
     */
    long getExpire(String key, TimeUnit timeUnit);

    /**
     * 获取缓存键的剩余过期时间（秒为单位）。
     *
     * @param key 缓存键
     * @return 剩余过期时间（秒），如果键不存在返回-2，如果键存在但没有设置过期时间返回-1
     */
    default long getExpire(String key) {
        return getExpire(key, TimeUnit.SECONDS);
    }


    /**
     * <h5>查询满足pattern 的所有key</h5>
     * @param pattern 匹配模式
     * @return 满足模式的所有键 TODO 其实是0-100
     */
    Set<String> scan(String pattern);

    // =======================================================================
    // ======================== Hash (哈希) 操作 ============================
    // =======================================================================

    /**
     * <h5>向哈希表中存入一个字段和值</h5>
     * <p>如果哈希表不存在，一个新的哈希表会被创建</p>
     * <p>对应 Redis 命令: <code>HSET</code></p>
     *
     * @param key   哈希表的键
     * @param field 字段
     * @param value 值（将被序列化存储）
     * @param <T>   值的类型
     */
    <T> void hSet(String key, String field, T value);

    /**
     * <h5>向哈希表中存入一个字段和值，并为整个哈希表设置过期时间</h5>
     * <p>这是一个原子性复合操作，使用 Redis Pipeline 或 Lua 脚本确保原子性</p>
     * <p>对应 Redis 命令: <code>HSET + EXPIRE</code></p>
     *
     * @param key      哈希表的键
     * @param field    字段
     * @param value    值（将被序列化存储）
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @param <T>      值的类型
     */
    <T> void hSet(String key, String field, T value, long timeout, TimeUnit timeUnit);

    /**
     * <h5>一次性向哈希表中存入多个字段和值</h5>
     * <p>对应 Redis 命令: <code>HMSET</code> 或 <code>HSET</code> (Redis 4.0+)</p>
     *
     * @param key 哈希表的键
     * @param map 包含多个字段和值的Map（值将被序列化存储，可以是不同类型）
     */
    void hMSet(String key, Map<String, Object> map);

    /**
     * <h5>一次性向哈希表中存入多个字段和值，并为整个哈希表设置过期时间</h5>
     * <p>这是一个原子性复合操作，使用 Redis Pipeline 或 Lua 脚本确保原子性</p>
     * <p>对应 Redis 命令: <code>HMSET + EXPIRE</code></p>
     *
     * @param key      哈希表的键
     * @param map      包含多个字段和值的Map（值将被序列化存储，可以是不同类型）
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     */
    void hMSet(String key, Map<String, Object> map, long timeout, TimeUnit timeUnit);

    /**
     * <h5>从哈希表中获取一个字段的值并反序列化为指定类型</h5>
     * <p>对应 Redis 命令: <code>HGET</code></p>
     *
     * @param key   哈希表的键
     * @param field ��段
     * @param clazz 值的类型Class对象
     * @param <T>   值的类型
     * @return 一个包含值的Optional，如果哈希表或字段不存在则为空
     */
    <T> Optional<T> hGet(String key, String field, Class<T> clazz);

    /**
     * <h5>从哈希表中获取一个字段的字符串值</h5>
     * <p>对应 Redis 命令: <code>HGET</code></p>
     *
     * @param key   哈希表的键
     * @param field 字段
     * @return 一个包含字符串值的Optional，如果哈希表或字段不存在则为空
     */
    Optional<String> hGet(String key, String field);

    /**
     * <h5>获取哈希表中所有的字段和值</h5>
     * <p>对应 Redis 命令: <code>HGETALL</code></p>
     *
     * @param key   哈希表的键
     * @param clazz 值的类型Class对象
     * @param <T>   值的类型
     * @return 一个包含所有字段和值的Map，如果哈希表不存在则返回空Map
     */
    <T> Map<String, T> hGetAll(String key, Class<T> clazz);

    /**
     * <h5>获取哈希表中所有的字段和字符串值</h5>
     * <p>对应 Redis 命令: <code>HGETALL</code></p>
     *
     * @param key 哈希表的键
     * @return 一个包含所有字段和字符串值的Map，如果哈希表不存在则返回空Map
     */
    Map<String, String> hGetAll(String key);

    /**
     * <h5>获取哈希表中一个或多个字段的值</h5>
     * <p>对应 Redis 命令: <code>HMGET</code></p>
     *
     * @param key    哈希表的键
     * @param fields 要获取的字段列表
     * @param clazz  值的类型Class对象
     * @param <T>    值的类型
     * @return 包含��请求字段值的列表，如果字段不存在，对应位置为null
     */
    <T> List<T> hMGet(String key, List<String> fields, Class<T> clazz);

    /**
     * <h5>获取哈希表中一个或多个字段的字符串值</h5>
     * <p>对应 Redis 命令: <code>HMGET</code></p>
     *
     * @param key    哈希表的键
     * @param fields 要获取的字段列表
     * @return 包含所请求字段值的列表，如果字段不存在，对应位置为null
     */
    List<String> hMGet(String key, List<String> fields);

    /**
     * <h5>删除哈希表中的一个或多个字段</h5>
     * <p>对应 Redis 命令: <code>HDEL</code></p>
     *
     * @param key    哈希表的键
     * @param fields 要删除的字段（可变参数）
     * @return 被成功删除的字段数量
     */
    long hDel(String key, String... fields);

    /**
     * <h5>检查哈希表中是否存在指定的字段</h5>
     * <p>对应 Redis 命令: <code>HEXISTS</code></p>
     *
     * @param key   哈希表的键
     * @param field 字段
     * @return 如果字段存在返回true，否则返回false
     */
    boolean hExists(String key, String field);

    /**
     * <h5>获取哈希表中字段的数量</h5>
     * <p>对应 Redis 命令: <code>HLEN</code></p>
     *
     * @param key 哈希表的键
     * @return 字段数量，如果键不存��返回0
     */
    long hLen(String key);

    /**
     * <h5>为哈希表中的字段值增加指定增量</h5>
     * <p>对应 Redis 命令: <code>HINCRBY</code></p>
     *
     * @param key       哈希表的键
     * @param field     字段
     * @param increment 增量
     * @return 增加后的值
     */
    long hIncrBy(String key, String field, long increment);

    /**
     * <h5>获取哈希表中所有的字段和原始值</h5>
     * <p>对应 Redis 命令: <code>HGETALL</code></p>
     *
     * @param key 哈希表的键
     * @return 一个包含所有字段和原始值的Map，如果哈希表不存在则返回空Map
     */
    Map<String, Object> hGetAllAsObject(String key);

    // =======================================================================
    // ======================== Set (集合) 操作 ==============================
    // =======================================================================

    /**
     * <h5>向集合中添加一个或多个成员</h5>
     * <p>对应 Redis 命令: <code>SADD</code></p>
     * <p>如果集合不存在，会创建一个新的集合</p>
     *
     * @param key     集合的键
     * @param members 要添加的成员（可变参数）
     * @param <T>     成员的类型
     * @return 被添加到集合中的新元素的数量，不包括被忽略的已经存在于集合中的元素
     */
    <T> long sAdd(String key, T... members);

    /**
     * <h5>从集合中移除一个或多个成员</h5>
     * <p>对应 Redis 命令: <code>SREM</code></p>
     * <p>不存在的成员会被忽略</p>
     *
     * @param key     集合的键
     * @param members 要移除的成员（可变参数）
     * @param <T>     成员的类型
     * @return 被成功移除的元素的数量，不包括不存在的成员
     */
    <T> long sRem(String key, T... members);

    /**
     * <h5>获取集合中的所有成员</h5>
     * <p>对应 Redis 命令: <code>SMEMBERS</code></p>
     *
     * @param key   集合的键
     * @param clazz 成员的类型Class对象
     * @param <T>   成员的类型
     * @return 包含集合中所有成员的Set，如果集合不存在则返回空Set
     */
    <T> Set<T> sMembers(String key, Class<T> clazz);

    /**
     * <h5>检查成员是否是集合的成员</h5>
     * <p>对应 Redis 命令: <code>SISMEMBER</code></p>
     *
     * @param key    集合的键
     * @param member 要检查的成员
     * @return 如果成员是集合的成员返回true，否则返回false
     */
    boolean sIsMember(String key, Object member);

    /**
     * <h5>获取集合的成员数</h5>
     * <p>对应 Redis 命令: <code>SCARD</code></p>
     *
     * @param key 集合的键
     * @return 集合的成员数量，如果集合不存在返回0
     */
    long sCard(String key);

    /**
     * <h5>随机移除并返回集合中的一个成员</h5>
     * <p>对应 Redis 命令: <code>SPOP</code></p>
     *
     * @param key   集合的键
     * @param clazz 成员的类型Class对象
     * @param <T>   成员的类型
     * @return 被移除的成员，如果集合为空则返回Optional.empty()
     */
    <T> Optional<T> sPop(String key, Class<T> clazz);

    /**
     * <h5>随机获取集合中的一个成员（不移除）</h5>
     * <p>对应 Redis 命令: <code>SRANDMEMBER</code></p>
     *
     * @param key   集合的键
     * @param clazz 成员的类型Class对象
     * @param <T>   成员的类型
     * @return 随机选择的成员，如果集合为空则返回Optional.empty()
     */
    <T> Optional<T> sRandMember(String key, Class<T> clazz);

    /**
     * <h5>获取多个集合的交集</h5>
     * <p>对应 Redis 命令: <code>SINTER</code></p>
     *
     * @param clazz 成员的类型Class对象
     * @param keys  集合的键列表
     * @param <T>   成员的类型
     * @return 包含交集成员的Set
     */
    <T> Set<T> sInter(Class<T> clazz, String... keys);

    /**
     * <h5>获取多个集合的并集</h5>
     * <p>对应 Redis 命令: <code>SUNION</code></p>
     *
     * @param clazz 成员的类型Class对象
     * @param keys  集合的键列表
     * @param <T>   成员的类型
     * @return 包含并集成员的Set
     */
    <T> Set<T> sUnion(Class<T> clazz, String... keys);

    /**
     * <h5>获取第一个集合与其他集合的差集</h5>
     * <p>对应 Redis 命令: <code>SDIFF</code></p>
     *
     * @param clazz 成员的类型Class对象
     * @param keys  集合的键列表，第一个为基准集合
     * @param <T>   成员的类型
     * @return 包含差集成员的Set
     */
    <T> Set<T> sDiff(Class<T> clazz, String... keys);

    // =======================================================================
    // ======================== List (列表) 操作 =============================
    // =======================================================================

    /**
     * <h5>将一个或多个值插入到列表头部</h5>
     * <p>对应 Redis 命令: <code>LPUSH</code></p>
     * <p>如果列表不存在，会创建一个新的列表</p>
     *
     * @param key    列表的键
     * @param values 要插入的值（可变参数）
     * @param <T>    值的类型
     * @return 执行LPUSH操作后，列表的长度
     */
    <T> long lPush(String key, T... values);

    /**
     * <h5>将一个或多个值插入到列表尾部</h5>
     * <p>对应 Redis 命令: <code>RPUSH</code></p>
     * <p>如果列表不存在，会创建一个新的列表</p>
     *
     * @param key    列表的键
     * @param values 要插入的值（可变参数）
     * @param <T>    值的类型
     * @return 执行RPUSH操作后，列表的长度
     */
    <T> long rPush(String key, T... values);

    /**
     * <h5>移除并返回列表的第一个元素</h5>
     * <p>对应 Redis 命令: <code>LPOP</code></p>
     *
     * @param key   列表的键
     * @param clazz 元素���类型Class对象
     * @param <T>   元素的类型
     * @return 被移除的元素，如果列表为空则返回Optional.empty()
     */
    <T> Optional<T> lPop(String key, Class<T> clazz);

    /**
     * <h5>移除并返回列表的最后一个元素</h5>
     * <p>对应 Redis 命令: <code>RPOP</code></p>
     *
     * @param key   列表的键
     * @param clazz 元素的类型Class对象
     * @param <T>   元素的类型
     * @return 被移除的元素，如果列表为空则返回Optional.empty()
     */
    <T> Optional<T> rPop(String key, Class<T> clazz);

    /**
     * <h5>获取列表的长度</h5>
     * <p>对应 Redis 命令: <code>LLEN</code></p>
     *
     * @param key 列表的键
     * @return 列表的长度，如果列表不存在返回0
     */
    long lLen(String key);

    /**
     * <h5>通过索引获取列表中的元素</h5>
     * <p>对应 Redis 命令: <code>LINDEX</code></p>
     * <p>索引为负数时从列表尾部开始计数，-1表示最后一个元素</p>
     *
     * @param key   列表的键
     * @param index 索引位置
     * @param clazz 元素的类型Class对象
     * @param <T>   元素的类型
     * @return 指定索引位置的元素，如果索引���出范围则返回Optional.empty()
     */
    <T> Optional<T> lIndex(String key, long index, Class<T> clazz);

    /**
     * <h5>获取列表指定范围内的元素</h5>
     * <p>对应 Redis 命令: <code>LRANGE</code></p>
     * <p>索引为负数时从列表尾部开始计数，-1表示最后一个元素</p>
     *
     * @param key   列表的键
     * @param start 开始索引（包含）
     * @param end   结束索引（包含）
     * @param clazz 元素的类型Class对象
     * @param <T>   元素的类型
     * @return 包含指定范围内元素的List
     */
    <T> List<T> lRange(String key, long start, long end, Class<T> clazz);

    /**
     * <h5>通过索引设置列表元素的值</h5>
     * <p>对应 Redis 命令: <code>LSET</code></p>
     * <p>索引为负数时从列表尾部开始计数，-1表示最后一个元素</p>
     *
     * @param key   列表的键
     * @param index 索引位置
     * @param value 新的值
     * @param <T>   值的类型
     * @throws IndexOutOfBoundsException 当索引超出范围时
     */
    <T> void lSet(String key, long index, T value);

    /**
     * <h5>移除列表中与参数value相等的元素</h5>
     * <p>对应 Redis 命令: <code>LREM</code></p>
     * <ul>
     *   <li>count > 0: 从表头开始向表尾搜索，移除与value相等的元素，数量为count</li>
     *   <li>count < 0: 从表尾开始向表头搜索，移除与value相等的元素，数量为count的绝对值</li>
     *   <li>count = 0: 移除表中所有与value相等的值</li>
     * </ul>
     *
     * @param key   列表的键
     * @param count 移除的数量和方向
     * @param value 要移除的值
     * @param <T>   值的类型
     * @return 被移除元素的数量
     */
    <T> long lRem(String key, long count, T value);

    /**
     * <h5>对列表进行修剪，让列表只保留指定区间内的元素</h5>
     * <p>对应 Redis 命令: <code>LTRIM</code></p>
     * <p>索引为负数时从列表尾部开始计数，-1表示最后一个元素</p>
     *
     * @param key   列表的键
     * @param start 开始索引（包含）
     * @param end   结束索引（包含）
     */
    void lTrim(String key, long start, long end);

    /**
     * <h5>在列表的元素前或者后插入元素</h5>
     * <p>对应 Redis 命令: <code>LINSERT</code></p>
     *
     * @param key    列表的键
     * @param before 是否在pivot元素前插入（true为前，false为后）
     * @param pivot  参考元素
     * @param value  要插入的值
     * @param <T>    值的类型
     * @return 插入操作后列表的长度，如果没有找到pivot元素返回-1
     */
    <T> long lInsert(String key, boolean before, T pivot, T value);

    // =======================================================================
    // ====================== Pub/Sub (发布/订阅) 操作 ======================
    // =======================================================================

    /**
     * <h5>向指定频道发布消息</h5>
     * <p>对应 Redis 命令: <code>PUBLISH</code></p>
     *
     * @param channel 频道名称
     * @param message 消息内容
     * @return 接收到消息的订阅者数量
     */
    long publish(String channel, String message);

    /**
     * <h5>向指定频道发布对象消息</h5>
     * <p>对象将被序列化为JSON后发布</p>
     * <p>对应 Redis 命令: <code>PUBLISH</code></p>
     *
     * @param channel 频道名称
     * @param message 消息对象（将被序列化）
     * @param <T>     消息对象类型
     * @return 接收到消息的订阅者数量
     */
    <T> long publishObject(String channel, T message);

//    /**
//     * <h5>订阅一个或多个频道</h5>
//     * <p>对应 Redis 命令: <code>SUBSCRIBE</code></p>
//     * <p>注意：此方法会阻塞当前线程，建议在单独的线程中调用</p>
//     *
//     * @param messageListener 消息监听器
//     * @param channels        要订阅的频道列表
//     */
//    void subscribe(MessageListener messageListener, String... channels);
//
//    /**
//     * <h5>订阅匹配模式的频道</h5>
//     * <p>对应 Redis 命令: <code>PSUBSCRIBE</code></p>
//     * <p>注意：此方法会阻塞当前线程，建议在单独的线程中调用</p>
//     *
//     * @param messageListener 消息监听器
//     * @param patterns        频道模式列表（支持通配符）
//     */
//    void pSubscribe(MessageListener messageListener, String... patterns);
//
//    /**
//     * <h5>取消订阅指定频道</h5>
//     * <p>对应 Redis 命令: <code>UNSUBSCRIBE</code></p>
//     *
//     * @param channels 要取消订阅的频道列表，如果为空则取消所有订阅
//     */
//    void unsubscribe(String... channels);
//
//    /**
//     * <h5>取消订阅匹配模式的频道</h5>
//     * <p>对应 Redis 命令: <code>PUNSUBSCRIBE</code></p>
//     *
//     * @param patterns 要取消订阅的模式列表，如果为空则取消所有模式订阅
//     */
//    void pUnsubscribe(String... patterns);
//
//    /**
//     * <h5>消息监听器接口</h5>
//     * <p>用于处理接收到的发布/订阅消息</p>
//     */
//    interface MessageListener {
//        /**
//         * 处理接收到的消息
//         *
//         * @param channel 频道名称
//         * @param message 消息内容
//         */
//        void onMessage(String channel, String message);
//
//        /**
//         * 处理通过模式订阅接收到的消息
//         *
//         * @param pattern 匹配的模式
//         * @param channel 实际的频道名称
//         * @param message 消息内容
//         */
//        default void onPatternMessage(String pattern, String channel, String message) {
//            onMessage(channel, message);
//        }
//    }
}
