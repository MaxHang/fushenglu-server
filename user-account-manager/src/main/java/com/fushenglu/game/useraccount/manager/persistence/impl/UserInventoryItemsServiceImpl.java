package com.fushenglu.game.useraccount.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.useraccount.manager.entity.UserInventoryItems;
import com.fushenglu.game.useraccount.manager.persistence.UserInventoryItemsService;
import com.fushenglu.game.useraccount.manager.mapper.UserInventoryItemsMapper;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【user_inventory_items(用户仓库道具表)】的数据库操作Service实现
* @createDate 2025-09-22 22:45:03
*/
@Service
public class UserInventoryItemsServiceImpl extends ServiceImpl<UserInventoryItemsMapper, UserInventoryItems>
    implements UserInventoryItemsService{

}




