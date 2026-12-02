package com.example.crowdfunding.service.impl;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.ResultCode;
import com.example.crowdfunding.entity.Order;
import com.example.crowdfunding.entity.Project;
import com.example.crowdfunding.entity.User;
import com.example.crowdfunding.exception.BusinessException;
import com.example.crowdfunding.mapper.OrderMapper;
import com.example.crowdfunding.mapper.ProjectMapper;
import com.example.crowdfunding.mapper.SupporterMapper;
import com.example.crowdfunding.mapper.UserMapper;
import com.example.crowdfunding.service.MessageService;
import com.example.crowdfunding.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/**
 * 订单Service实现类
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private ProjectMapper projectMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private SupporterMapper supporterMapper;
    
    @Autowired
    private com.example.crowdfunding.mapper.ProgressMapper progressMapper;
    
    @Override
    @Transactional
    public Order createOrder(Long userId, Long projectId, Integer quantity) {
        // 查询项目
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.PROJECT_NOT_FOUND);
        }
        
        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo(userId));
        order.setUserId(userId);
        order.setProjectId(projectId);
        order.setProjectTitle(project.getTitle());
        order.setUnitPrice(project.getUnitPrice());
        order.setQuantity(quantity);
        order.setTotalAmount(project.getUnitPrice().multiply(new BigDecimal(quantity)));
        order.setStatus("paid"); // 模拟支付，直接标记为已支付
        order.setPaymentMethod("模拟支付");
        order.setPaymentTime(LocalDateTime.now());
        order.setUserName(user.getRealName());
        order.setUserPhone(user.getPhone());
        order.setUserAddress(user.getAddress() != null ? user.getAddress() : "");
        
        int result = orderMapper.insert(order);
        if (result <= 0) {
            throw new BusinessException("订单创建失败");
        }
        
        log.info("用户[{}]创建订单[{}]，项目[{}]，数量：{}，金额：{}", 
                userId, order.getOrderNo(), projectId, quantity, order.getTotalAmount());
        
        // 发送订单创建通知
        try {
            messageService.sendMessage(
                userId,
                "order",
                "支持成功",
                String.format("您已成功支持项目「%s」%d件，支付金额¥%s", 
                    project.getTitle(), quantity, order.getTotalAmount()),
                projectId
            );
        } catch (Exception e) {
            log.error("发送订单通知失败", e);
        }
        
        return order;
    }
    
    @Override
    public PageResult<Order> getMyOrders(Long userId, Integer page, Integer size, String status) {
        int offset = (page - 1) * size;
        
        List<Order> orderList = orderMapper.selectMyOrders(userId, offset, size, status);
        Long total = orderMapper.countMyOrders(userId, status);
        
        PageResult<Order> pageResult = new PageResult<>(total, orderList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    public PageResult<Order> getProjectOrders(Long projectId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        
        List<Order> orderList = orderMapper.selectByProject(projectId, offset, size);
        Long total = orderMapper.countByProject(projectId);
        
        PageResult<Order> pageResult = new PageResult<>(total, orderList);
        pageResult.setPage(page);
        pageResult.setSize(size);
        pageResult.calculatePages();
        
        return pageResult;
    }
    
    @Override
    public Order getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }
    
    @Override
    @Transactional
    public void refundProjectOrders(Long projectId, String refundReason) {
        // 查询项目的所有已支付订单
        List<Order> paidOrders = orderMapper.selectPaidOrdersByProject(projectId);
        
        if (paidOrders.isEmpty()) {
            log.info("项目[{}]没有需要退款的订单", projectId);
            return;
        }
        
        log.info("开始处理项目[{}]的退款，共{}个订单", projectId, paidOrders.size());
        
        // 批量处理退款
        for (Order order : paidOrders) {
            try {
                // 更新订单状态为退款中
                orderMapper.updateToRefunding(order.getId(), refundReason);
                
                // 模拟退款处理（延迟模拟）
                Thread.sleep(100); // 模拟退款处理时间
                
                // 更新订单状态为已退款
                orderMapper.updateToRefunded(order.getId());
                
                // 发送退款通知
                messageService.sendMessage(
                    order.getUserId(),
                    "refund",
                    "退款通知",
                    String.format("您的订单%s已退款，退款金额¥%s，预计3-5个工作日到账", 
                        order.getOrderNo(), order.getTotalAmount()),
                    projectId
                );
                
                log.info("订单[{}]退款成功，金额：{}", order.getOrderNo(), order.getTotalAmount());
            } catch (Exception e) {
                log.error("订单[{}]退款失败", order.getOrderNo(), e);
                // 继续处理下一个订单
            }
        }
        
        log.info("项目[{}]退款处理完成", projectId);
    }
    
    @Override
    @Transactional
    public void updateOrderLogistics(Long orderId, String logisticsNo, String logisticsCompany) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"paid".equals(order.getStatus())) {
            throw new BusinessException("只有已支付订单才能发货");
        }
        
        // 更新物流信息和订单状态为shipping（待收货）
        int result = orderMapper.updateLogistics(orderId, logisticsNo, logisticsCompany);
        if (result <= 0) {
            throw new BusinessException("更新物流信息失败");
        }
        
        // 更新订单状态为shipping（待收货）
        orderMapper.updateStatus(orderId, "shipping");
        
        log.info("订单[{}]物流信息已更新：{} - {}，状态更新为待收货", order.getOrderNo(), logisticsCompany, logisticsNo);
        
        // 检查项目的所有订单是否都已发货
        checkAndUpdateProjectShippingStatus(order.getProjectId());
        
        // 发送发货通知
        try {
            messageService.sendMessage(
                order.getUserId(),
                "shipping",
                "发货通知",
                String.format("您的订单%s已发货，物流公司：%s，物流单号：%s，请注意查收", 
                    order.getOrderNo(), logisticsCompany, logisticsNo),
                order.getProjectId()
            );
        } catch (Exception e) {
            log.error("发送发货通知失败", e);
        }
    }
    
    /**
     * 检查并更新项目发货状态
     * 如果项目的所有订单都已发货，则更新项目状态为shipped
     */
    private void checkAndUpdateProjectShippingStatus(Long projectId) {
        try {
            // 查询项目
            Project project = projectMapper.selectById(projectId);
            if (project == null) {
                log.warn("项目[{}]不存在，无法更新发货状态", projectId);
                return;
            }
            
            // 只有success和producing状态的项目才需要检查
            if (!"success".equals(project.getStatus()) && !"producing".equals(project.getStatus())) {
                log.info("项目[{}]状态为{}，无需检查发货状态", projectId, project.getStatus());
                return;
            }
            
            // 查询项目的所有已支付订单
            List<Order> paidOrders = orderMapper.selectPaidOrdersByProject(projectId);
            if (paidOrders == null || paidOrders.isEmpty()) {
                log.warn("项目[{}]没有已支付订单", projectId);
                return;
            }
            
            // 检查是否所有订单都已发货
            boolean allShipped = true;
            for (Order order : paidOrders) {
                if (!"shipping".equals(order.getStatus()) && !"completed".equals(order.getStatus())) {
                    allShipped = false;
                    break;
                }
            }
            
            // 如果所有订单都已发货，更新项目状态为shipped
            if (allShipped) {
                project.setStatus("shipped");
                project.setUpdateTime(LocalDateTime.now());
                projectMapper.updateById(project);
                log.info("项目[{}]所有订单已发货，状态更新为shipped", projectId);
                
                // 创建进度记录：项目已全部发货
                try {
                    com.example.crowdfunding.entity.Progress progress = new com.example.crowdfunding.entity.Progress();
                    progress.setProjectId(projectId);
                    progress.setStage("shipping");
                    progress.setDescription("项目所有订单已全部发货完成");
                    progress.setCreateTime(LocalDateTime.now());
                    progressMapper.insert(progress);
                    log.info("项目[{}]发货进度记录已创建", projectId);
                } catch (Exception e) {
                    log.error("创建发货进度记录失败", e);
                }
                
                // 通知所有支持者项目已全部发货
                try {
                    List<Long> supporterIds = supporterMapper.selectDistinctUserIdsByProject(projectId);
                    for (Long supporterId : supporterIds) {
                        messageService.sendMessage(
                            supporterId,
                            "project_update",
                            "项目已全部发货",
                            String.format("您支持的项目《%s》已全部发货完成，请注意查收物流信息", project.getTitle()),
                            projectId
                        );
                    }
                } catch (Exception e) {
                    log.error("发送项目发货通知失败", e);
                }
            } else {
                log.info("项目[{}]还有订单未发货，暂不更新项目状态", projectId);
            }
        } catch (Exception e) {
            log.error("检查项目发货状态失败", e);
            // 不抛出异常，不影响订单发货流程
        }
    }
    
    @Override
    @Transactional
    public void applyRefund(Long orderId, Long userId) {
        // 1. 查询订单并验证权限
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        
        // 2. 【关键】验证订单状态 - 防止重复退款
        if ("refunded".equals(order.getStatus()) || "refunding".equals(order.getStatus())) {
            throw new BusinessException("订单已退款或正在退款中，请勿重复操作");
        }
        if (!"paid".equals(order.getStatus())) {
            throw new BusinessException("只有已支付订单才能退款");
        }
        
        // 3. 查询项目并验证状态
        Project project = projectMapper.selectById(order.getProjectId());
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        if (!"crowdfunding".equals(project.getStatus())) {
            throw new BusinessException("众筹已结束，无法退款");
        }
        
        log.info("订单[{}]开始退款处理，订单金额：{}，项目当前金额：{}，支持人数：{}", 
                order.getOrderNo(), order.getTotalAmount(), project.getCurrentAmount(), project.getCurrentSupporters());
        
        // 4. 更新订单状态为退款中
        int result = orderMapper.updateStatus(orderId, "refunding");
        if (result <= 0) {
            throw new BusinessException("更新订单状态失败");
        }
        
        // 5. 极速退款处理（未发货订单直接退款）
        // 实际应调用支付接口，这里模拟极速到账
        
        // 6. 【关键】更新订单状态为已退款 - 必须更新整个订单对象
        order.setStatus("refunded");
        order.setRefundReason("用户主动申请退款");
        order.setRefundTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        log.info("订单[{}]状态已更新为refunded", order.getOrderNo());
        
        // 7. 删除支持记录（从"我的支持"中移除）
        try {
            int deleteCount = supporterMapper.deleteByOrderId(orderId);
            log.info("订单[{}]对应的支持记录已删除，删除数量：{}", order.getOrderNo(), deleteCount);
        } catch (Exception e) {
            log.error("删除支持记录失败", e);
            // 不影响退款流程，继续执行
        }
        
        // 8. 【关键】更新项目进度 - 防止出现负数
        BigDecimal newAmount = project.getCurrentAmount().subtract(order.getTotalAmount());
        Integer newSupporters = project.getCurrentSupporters() - 1;
        
        // 防止出现负数
        if (newAmount.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("项目[{}]已筹金额即将为负，强制设置为0。当前：{}，退款：{}", 
                    project.getId(), project.getCurrentAmount(), order.getTotalAmount());
            newAmount = BigDecimal.ZERO;
        }
        if (newSupporters < 0) {
            log.warn("项目[{}]支持人数即将为负，强制设置为0。当前：{}", project.getId(), project.getCurrentSupporters());
            newSupporters = 0;
        }
        
        project.setCurrentAmount(newAmount);
        project.setCurrentSupporters(newSupporters);
        project.setUpdateTime(LocalDateTime.now());
        projectMapper.updateById(project);
        
        log.info("订单[{}]退款成功，项目[{}]进度已更新：已筹金额 {} -> {}，支持人数 {} -> {}", 
                order.getOrderNo(), project.getId(), 
                project.getCurrentAmount().add(order.getTotalAmount()), project.getCurrentAmount(),
                project.getCurrentSupporters() + 1, project.getCurrentSupporters());
        
        // 9. 发送退款通知
        try {
            messageService.sendMessage(
                userId,
                "refund",
                "退款成功",
                String.format("您的订单%s退款成功，退款金额¥%s，已极速到账", 
                    order.getOrderNo(), order.getTotalAmount()),
                project.getId()
            );
        } catch (Exception e) {
            log.error("发送退款通知失败", e);
        }
    }
    
    @Override
    @Transactional
    public void confirmReceipt(Long orderId, Long userId) {
        // 1. 查询订单并验证权限
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此订单");
        }
        
        // 2. 验证订单状态
        if (!"shipping".equals(order.getStatus())) {
            throw new BusinessException("只有待收货订单才能确认收货");
        }
        
        log.info("用户[{}]开始确认收货，订单号：{}", userId, order.getOrderNo());
        
        // 3. 更新订单状态为已完成
        int result = orderMapper.updateStatus(orderId, "completed");
        if (result <= 0) {
            throw new BusinessException("更新订单状态失败");
        }
        
        log.info("订单[{}]已确认收货，状态更新为completed", order.getOrderNo());
        
        // 4. 发送确认收货通知
        try {
            messageService.sendMessage(
                userId,
                "order",
                "确认收货成功",
                String.format("您已确认收到订单%s的商品，感谢您的支持！", order.getOrderNo()),
                order.getProjectId()
            );
        } catch (Exception e) {
            log.error("发送确认收货通知失败", e);
        }
    }
    
    /**
     * 生成订单号
     * 格式：ORD + 时间戳(14位) + 用户ID(6位补0) + 随机数(4位)
     */
    private String generateOrderNo(Long userId) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String userIdStr = String.format("%06d", userId);
        int random = 1000 + new Random().nextInt(9000);
        return "ORD" + timestamp + userIdStr + random;
    }
    
}

