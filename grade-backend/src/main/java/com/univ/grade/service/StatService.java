package com.univ.grade.service;

import com.univ.grade.mapper.StatMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 首页看板与图表统计业务
 */
@Service
public class StatService {

    @Autowired private StatMapper statMapper;

    public Map<String, Object> overview() {
        return statMapper.overview();
    }

    public List<Map<String, Object>> distribution(Long semesterId, Long tcId) {
        return statMapper.distribution(semesterId, tcId);
    }

    public List<Map<String, Object>> majorAverage(Long semesterId) {
        return statMapper.majorAverage(semesterId);
    }

    public List<Map<String, Object>> semesterTrend() {
        return statMapper.semesterTrend();
    }

    public List<Map<String, Object>> scoreStatusPie() {
        return statMapper.scoreStatusPie();
    }

    public List<Map<String, Object>> ranking(Long classId, Long majorId, int limit) {
        return statMapper.ranking(classId, majorId, limit);
    }
}

