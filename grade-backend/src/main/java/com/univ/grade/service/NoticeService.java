package com.univ.grade.service;

import com.univ.grade.entity.Notice;
import com.univ.grade.entity.SysLog;
import com.univ.grade.mapper.LogMapper;
import com.univ.grade.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告通知业务
 */
@Service
public class NoticeService {

    @Autowired private NoticeMapper noticeMapper;
    @Autowired private LogMapper logMapper;

    public List<Notice> visible(String role) {
        return noticeMapper.listVisible(role);
    }

    public List<Notice> all() {
        return noticeMapper.listAll();
    }

    public void save(Notice notice, Long publisherId) {
        if (notice.getStatus() == null) notice.setStatus(1);
        if (notice.getId() == null) {
            notice.setPublisherId(publisherId);
            noticeMapper.insert(notice);
        } else {
            noticeMapper.update(notice);
        }
    }

    public void delete(Long id) {
        noticeMapper.delete(id);
    }

    public List<SysLog> logs() {
        return logMapper.listRecent();
    }
}
