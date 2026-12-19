-- 秒杀落库失败回滚：Redis 库存 +1，并移除该用户的已抢标记
-- KEYS[1] = stock:voucher:{voucherId}
-- KEYS[2] = seckill:order:{voucherId}
-- ARGV[1] = userId
-- 两条命令放进同一个脚本，避免只回补库存没移除用户或反过来

local stockKey = KEYS[1]
local orderKey = KEYS[2]
local userId = ARGV[1]

-- 库存键已过期就不重建，交给对账任务处理
if redis.call('EXISTS', stockKey) == 1 then
    redis.call('INCRBY', stockKey, 1)
end
redis.call('SREM', orderKey, userId)
return 1