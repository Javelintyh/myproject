package com.gdou.suyuan1.service;

import com.gdou.suyuan1.entity.NodeInfo;
import com.gdou.suyuan1.mapper.NodeInfoMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private final NodeInfoMapper nodeInfoMapper;

    public AuthService(NodeInfoMapper nodeInfoMapper) {
        this.nodeInfoMapper = nodeInfoMapper;
    }

    public NodeInfo login(String code, String password) {
        if (!StringUtils.hasText(code) || !StringUtils.hasText(password)) {
            System.out.println("登录失败：编码或密码为空");
            return null;
        }
        NodeInfo node = nodeInfoMapper.selectByCode(code);
        if (node == null) {
            System.out.println("登录失败：找不到企业编码 " + code);
            return null;
        }
        System.out.println("找到企业：" + node.getName() + " (数据库密码: " + node.getPassword() + ")");
        if (!password.equals(node.getPassword())) {
            System.out.println("登录失败：密码不匹配");
            return null;
        }
        return node;
    }

    public boolean updatePassword(Integer nodeId, String oldPassword, String newPassword) {
        NodeInfo node = nodeInfoMapper.selectById(nodeId);
        if (node == null) {
            return false;
        }
        if (!node.getPassword().equals(oldPassword)) {
            return false;
        }
        node.setPassword(newPassword);
        return nodeInfoMapper.updateById(node) > 0;
    }
}

