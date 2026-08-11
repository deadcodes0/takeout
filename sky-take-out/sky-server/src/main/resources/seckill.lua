-- 领券限量原子脚本
-- KEYS[1]: 库存 key，如 seckill:stock:<id>
-- KEYS[2]: 已领取用户集合 key，如 seckill:order:<id>
-- ARGV[1]: 用户ID
-- ARGV[2]: 每人限领张数 per_user_limit
local stock = tonumber(redis.call('GET', KEYS[1]))
if stock == nil or stock <= 0 then
    return -1   -- 库存不足
end

-- 判断该用户已领取数量是否达到上限
local limit = tonumber(ARGV[2])
local claimed = redis.call('SCARD', KEYS[2])
if claimed >= limit then
    return -2   -- 重复领取 / 已达领取上限
end

-- 扣减库存并记录用户已领取
redis.call('DECR', KEYS[1])
redis.call('SADD', KEYS[2], ARGV[1])
return 1        -- 成功
