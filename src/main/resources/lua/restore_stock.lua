-- 超时关单后回补 Redis 库存
-- KEYS[1] = stock:voucher:{voucherId}
-- 返回：1 回补成功 / 0 库存键不存在（未回补，需要人工或定时对账）

local stockKey = KEYS[1]
if redis.call('EXISTS', stockKey) == 0 then
    return 0
end
return redis.call('INCRBY', stockKey, 1)