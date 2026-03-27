package com.trip.hotel.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.trip.common.result.Result;
import com.trip.common.utils.JwtUtils;
import com.trip.common.utils.RedisUtils;
import com.trip.hotel.entity.Favorite;
import com.trip.hotel.entity.FlashSale;
import com.trip.hotel.entity.Hotel;
import com.trip.hotel.entity.Room;
import com.trip.hotel.feign.OrderFeignClient;
import com.trip.hotel.mapper.RoomMapper;

import com.trip.hotel.service.FlashSaleService;
import com.trip.hotel.service.HotelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.*;


@RestController
@RequestMapping("/api/hotel")
@RequiredArgsConstructor
public class HotelController {


    private final RoomMapper roomMapper;
    private final HotelService hotelService;
    private final RedisUtils redisUtils;
    private final FlashSaleService flashSaleService;
    private final OrderFeignClient orderFeignClient;
    
    /**
     * 验证登录并获取用户ID，如果未登录返回null
     */
    private Long validateAndGetUserId(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return JwtUtils.getUserId(token);
    }

    /**
     * 获取酒店列表
     * 
     * 说明：查询酒店列表，支持城市筛选和分页
     * 
     * @param city 城市筛选（可选）
     * @param page 页码，默认1
     * @param size 每页数量，默认10
     * @return 酒店列表及分页信息
     * 
     * 请求示例：
     * GET /api/hotel/list?city=上海&page=1&size=10
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": {
     *     "list": [{"id": 1, "name": "上海外滩酒店", "city": "上海", "rating": 4.8}],
     *     "page": 1,
     *     "size": 10
     *   }
     * }
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<Hotel> list = hotelService.listHotels(city, page, size);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("page", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    /**
     * 获取酒店详情
     * 
     * 说明：根据ID获取酒店详细信息
     * 
     * @param id 酒店ID
     * @return 酒店详细信息
     * 
     * 请求示例：
     * GET /api/hotel/1
     * 
     * 返回示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": {"id": 1, "name": "上海外滩酒店", "city": "上海", "rating": 4.8}
     * }
     */
    @GetMapping("/{id}")
    public Result<Hotel> getDetail(@PathVariable Long id) {
        Hotel hotel = hotelService.getHotelDetail(id);

        // 增加酒店点击热度
        redisUtils.hotelIncClick(id);
        return Result.success(hotel);
    }

    /**
     * 获取酒店房型列表
     * 
     * 说明：获取指定酒店的所有可用房型
     * 
     * @param id 酒店ID
     * @return 房型列表
     * 
     * 请求示例：
     * GET /api/hotel/1/rooms
     * 
     * 返回示例：
     * {"code": 200, "message": "success", "data": [{"id": 1, "name": "豪华大床房", "price": 888}]}
     */
    @GetMapping("/{id}/rooms")
    public Result<List<Room>> getRooms(@PathVariable Long id) {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Room::getHotelId, id);
        wrapper.gt(Room::getInventory, 0);  // 只显示有库存的房型
        /**
         * MyBatis-Plus 常用查询方法对比
         * 方法	含义	示例	SQL
         * eq	等于	wrapper.eq(Room::getId, 1)	WHERE id = 1
         * ne	不等于	wrapper.ne(Room::getStatus, 0)	WHERE status != 0
         * gt	大于	wrapper.gt(Room::getPrice, 500)	WHERE price > 500
         * ge	大于等于	wrapper.ge(Room::getInventory, 1)	WHERE inventory >= 1
         * lt	小于	wrapper.lt(Room::getPrice, 1000)	WHERE price < 1000
         * le	小于等于	wrapper.le(Room::getInventory, 10)	WHERE inventory <= 10
         * like	模糊查询	wrapper.like(Room::getName, "豪华")	WHERE name LIKE '%豪华%'
         */
        List<Room> rooms = roomMapper.selectList(wrapper);
        return Result.success(rooms);
    }

    /**
     * 获取房型详情
     * 
     * 说明：查看具体房型的详细信息
     * 
     * @param id 房型ID
     * @return 房型详细信息
     * 
     * 请求示例：
     * GET /api/hotel/room/1
     */
    @GetMapping("/room/{id}")
    public Result<Room> getRoomDetail(@PathVariable Long id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            return Result.error("房型不存在");
        }
        return Result.success(room);
    }

    /**
     * 价格日历查询
     * 
     * 说明：查询某房型在某日期范围内的价格和库存
     * 
     * @param roomId 房型ID
     * @param startDate 开始日期 (yyyy-MM-dd)
     * @param endDate 结束日期 (yyyy-MM-dd)
     * @return 价格日历信息
     * 
     * 请求示例：
     * GET /api/hotel/price/calendar?roomId=1&startDate=2026-04-01&endDate=2026-04-07
     *
     * 返回示例：
     * {"code": 200, "message": "success", "data": {"roomId": 1, "大房子": {"price": 888, "inventory": 10}, {"price": 888, "inventory": 10}}}
     */
    @GetMapping("/price/calendar")
    public Result<Map<String, Object>> getPriceCalendar(
            @RequestParam Long roomId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        /**
         * 使用mybatisplus来实现CRUD操作
         */
//        Room room = roomMapper.selectById(roomId);
//        if (room == null) {
//            return Result.error("房型不存在");
//        }
        
//        Map<String, Object> data = new HashMap<>();
//        data.put("roomId", roomId);
//        data.put("price", room.getPrice());
//        data.put("inventory", room.getInventory());

        Map<String, Object> data = hotelService.getPriceCalendar(roomId, startDate, endDate);
        return Result.success(data);
    }

    /**
     * 预订酒店
     * 
     * 说明：用户选择房型后提交预订请求，创建订单
     * 
     * @param params 预订参数，包含酒店ID、房型ID、入住日期、离店日期、房间数量等信息
     * @param token 用户认证令牌，用于识别当前登录用户
     * @return 预订结果，包含订单ID、支付信息等
     * 
     * 请求示例：
     * POST /api/hotel/book
     * Content-Type: application/json
     * token: user_token_here
     * 
     * {
     *   "hotelId": 1,
     *   "roomId": 2,
     *   "checkInDate": "2026-05-10",
     *   "checkOutDate": "2026-05-12",
     *   "roomCount": 1,
     *   "guestName": "张三",
     *   "guestPhone": "13800138000"
     * }
     */
    @PostMapping("/book")
    @SentinelResource(value = "/hotel/book", blockHandler = "bookBlock")
    public Result<Map<String, Object>> bookHotel(
            @RequestBody Map<String, Object> params,
            @RequestHeader(value = "token", required = false) String token) {
        Map<String, Object> data = hotelService.bookHotel(params, token);
        return Result.success(data);
    }
    
    /**
     * 预订酒店限流降级处理
     */
    public Result<Map<String, Object>> bookBlock(Map<String, Object> params, String token, BlockException e) {
        return Result.error(429, "预订繁忙，请稍后重试");
    }

    /**
     * 获取酒店热度排名
     * 
     * 请求示例：
     * GET /api/hotel/ranking?limit=10
     */
    @GetMapping("/ranking")
    public Result<List<Map<String, Object>>> getRanking(
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> ranking = redisUtils.getHotelRankingDetail(limit);
        /**
         * 说明：从缓Redis获取酒店热度排名
         * 缓存排行榜数据
         * 高性能 - 排行榜是高频读取场景，Redis 内存查询比数据库快得多
         * 减轻数据库压力 - 避免每次请求都执行复杂的排序聚合查询
         * 实时性可接受 - 排行榜不需要绝对实时，秒级延迟对用户无感知
         */
        return Result.success(ranking);
    }

    /**
     * 收藏酒店
     * 
     * POST /api/hotel/favorite
     */
    @PostMapping("/favorite")
    public Result<String> addFavorite(
            @RequestParam Long hotelId,
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = JwtUtils.getUserId(token);
        
        // 检查是否已收藏
        Favorite existing = hotelService.getFavorite(userId, hotelId);
        if (existing != null) {
            return Result.error("您已收藏过该酒店");
        }
        
        // 添加收藏
        hotelService.addFavorite(userId, hotelId);
        // 增加热度
        redisUtils.hotelIncFavorite(hotelId);
        
        return Result.success("收藏成功");
    }

    /**
     * 取消收藏
     * 
     * DELETE /api/hotel/favorite/{hotelId}
     */
    @DeleteMapping("/favorite/{hotelId}")
    public Result<String> removeFavorite(
            @PathVariable Long hotelId,
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = JwtUtils.getUserId(token);
        
        hotelService.removeFavorite(userId, hotelId);
        return Result.success("取消收藏成功");
    }

    /**
     * 获取收藏列表
     * 
     * GET /api/hotel/favorites
     */
    @GetMapping("/favorites")
    public Result<List<com.trip.hotel.entity.Hotel>> getFavorites(
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = JwtUtils.getUserId(token);
        
        List<Hotel> favorites = hotelService.getUserFavorites(userId);
        return Result.success(favorites);
    }

    // ==================== 秒杀相关接口 ====================

    /**
     * 获取进行中的秒杀活动列表
     * 秒杀活动列表接口，带Sentinel限流保护
     * 
     * GET /api/hotel/flash/list
     */
    @GetMapping("/flash/list")
    @SentinelResource(value = "/flash/list", blockHandler = "flashListBlock")
    public Result<List<FlashSale>> getFlashList() {
        List<FlashSale> list = flashSaleService.getActiveList();
        return Result.success(list);
    }
    
    /**
     * 秒杀列表限流降级处理
     */
    public Result<List<FlashSale>> flashListBlock(BlockException e) {
        return Result.error(429, "活动查询繁忙，请稍后重试");
    }

    /**
     * 获取秒杀活动详情
     * 
     * GET /api/hotel/flash/{id}
     */
    @GetMapping("/flash/{id}")
    public Result<FlashSale> getFlashDetail(@PathVariable Long id) {
        FlashSale flashSale = flashSaleService.getDetail(id);
        if (flashSale == null) {
            return Result.error("秒杀活动不存在");
        }
        return Result.success(flashSale);
    }

    /**
     * 获取秒杀活动剩余库存
     * 
     * GET /api/hotel/flash/{id}/inventory
     */
    @GetMapping("/flash/{id}/inventory")
    public Result<Integer> getFlashInventory(@PathVariable Long id) {
        int inventory = flashSaleService.getRemainInventory(id);
        return Result.success(inventory);
    }

    /**
     * 参与秒杀活动
     * 使用@SentinelResource添加限流保护
     * 
     * POST /api/hotel/flash/seckill
     * 
     * @SentinelResource参数：
     * - value: 资源名，对应SentinelRuleConfig中的配置
     * - blockHandler: 限流降级方法，当触发限流时调用
     * - fallback: 熔断降级方法，当触发熔断时调用
     */
    @PostMapping("/flash/seckill")
    @SentinelResource(value = "/flash/seckill", 
                     blockHandler = "seckillBlock",
                     fallback = "seckillFallback")
    public Result<String> seckill(
            @RequestParam Long id,
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = JwtUtils.getUserId(token);
        
        String result = flashSaleService.seckill(id, userId);
        return Result.success(result);
    }
    
    /**
     * 秒杀限流降级处理
     * 当QPS超过阈值时触发
     */
    public Result<String> seckillBlock(Long id, String token, BlockException e) {
        return Result.error(429, "秒杀人数过多，请稍后重试");
    }
    
    /**
     * 秒杀熔断降级处理
     * 当服务响应过慢或异常过多时触发
     */
    public Result<String> seckillFallback(Long id, String token, Throwable e) {
        return Result.error(503, "秒杀服务暂时不可用，请稍后重试");
    }
    
    // ==================== 订单相关接口 ====================
    
    /**
     * 获取用户订单列表
     * 
     * GET /api/hotel/orders?status=0&page=1&size=10
     */
    @GetMapping("/orders")
    public Result<Map<String, Object>> getOrders(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        
        Result<Map<String, Object>> result = orderFeignClient.getOrderList(status, page, size, token);
        return result;
//        return Result.success(result.getData());
    }
    
    /**
     * 支付订单
     * 
     * POST /api/hotel/order/pay?orderNo=xxx
     */
    @PostMapping("/order/pay")
    public Result<String> payOrder(
            @RequestParam String orderNo,
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        
        Result<String> result = orderFeignClient.payOrder(orderNo, token);
        return result;
    }
    
    /**
     * 取消订单
     * 
     * POST /api/hotel/order/cancel?orderNo=xxx
     */
    @PostMapping("/order/cancel")
    public Result<String> cancelOrder(
            @RequestParam String orderNo,
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        
        Result<String> result = orderFeignClient.cancelOrder(orderNo, token);
        return result;
    }
    
    /**
     * 获取订单详情
     * 
     * GET /api/hotel/order/{id}
     */
    @GetMapping("/order/{id}")
    public Result<Map<String, Object>> getOrderDetail(
            @PathVariable Long id,
            @RequestHeader(value = "token", required = false) String token) {
        if (validateAndGetUserId(token) == null) {
            return Result.error(401, "请先登录");
        }
        
        Result<Map<String, Object>> result = orderFeignClient.getOrderDetail(id, token);
        return result;
    }
}