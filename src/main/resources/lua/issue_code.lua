-- 一单一码：同一订单已存在券码时直接返回旧码，不存在才创建新码
-- KEYS[1] = order:code:{orderId}
-- KEYS[2] = voucher:code:{code}
-- ARGV[1] = orderId
-- ARGV[2] = 候选券码
-- ARGV[3] = 过期秒数
-- 返回：有效券码；候选码与已有券码冲突时返回 nil，由调用方重试

local orderCodeKey = KEYS[1]
local voucherCodeKey = KEYS[2]
local orderId = ARGV[1]
local candidate = ARGV[2]
local ttl = tonumber(ARGV[3])

local existing = redis.call('GET', orderCodeKey)
if existing then
    return existing
end

-- 用 SET NX 抢占订单码位，并发下只有一个请求能继续
if redis.call('SET', orderCodeKey, candidate, 'EX', ttl, 'NX') then
    if redis.call('EXISTS', voucherCodeKey) == 1 then
        redis.call('DEL', orderCodeKey)
        return false
    end
    redis.call('SET', voucherCodeKey, orderId, 'EX', ttl)
    return candidate
end

-- 没抢到说明别的请求刚生成，直接返回它生成的码
return redis.call('GET', orderCodeKey)