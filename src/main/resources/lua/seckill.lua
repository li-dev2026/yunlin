-- 抢券预扣脚本
-- KEYS[1] = stock:voucher:{voucherId}   库存
-- KEYS[2] = seckill:order:{voucherId}   已抢用户集合
-- ARGV[1] = userId
-- 返回：0 成功 / 1 库存不足 / 2 重复下单
-- 判断与扣减必须在同一个脚本里完成，否则“先查再扣”中间会插进别的请求，直接超卖。

local stockKey = KEYS[1]
local orderKey = KEYS[2]
local userId = ARGV[1]

local stock = redis.call('GET', stockKey)
if stock == false then
    return 1
end
if tonumber(stock) <= 0 then
    return 1
end

if redis.call('SISMEMBER', orderKey, userId) == 1 then
    return 2
end

redis.call('INCRBY', stockKey, -1)
redis.call('SADD', orderKey, userId)
return 0
