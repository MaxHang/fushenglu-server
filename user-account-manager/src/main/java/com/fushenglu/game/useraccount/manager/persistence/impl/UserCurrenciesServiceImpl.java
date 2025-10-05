package com.fushenglu.game.useraccount.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.useraccount.manager.entity.UserCurrencies;
import com.fushenglu.game.useraccount.manager.persistence.UserCurrenciesService;
import com.fushenglu.game.useraccount.manager.mapper.UserCurrenciesMapper;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【user_currencies(用户货币余额表)】的数据库操作Service实现
* @createDate 2025-09-22 22:45:03
*/
@Service
public class UserCurrenciesServiceImpl extends ServiceImpl<UserCurrenciesMapper, UserCurrencies>
    implements UserCurrenciesService{

}




