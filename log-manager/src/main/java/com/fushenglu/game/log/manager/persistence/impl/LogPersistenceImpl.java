package com.fushenglu.game.log.manager.persistence.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fushenglu.game.log.manager.entity.Log;
import com.fushenglu.game.log.manager.persistence.LogPersistence;
import com.fushenglu.game.log.manager.mapper.LogMapper;
import org.springframework.stereotype.Service;

/**
* @author xyh
* @description 针对表【log】的数据库操作Service实现
* @createDate 2025-09-22 22:48:04
*/
@Service
public class LogPersistenceImpl extends ServiceImpl<LogMapper, Log>
    implements LogPersistence {

}




