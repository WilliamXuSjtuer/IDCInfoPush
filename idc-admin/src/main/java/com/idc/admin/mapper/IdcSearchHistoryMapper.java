package com.idc.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.idc.admin.entity.IdcSearchHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface IdcSearchHistoryMapper extends BaseMapper<IdcSearchHistory> {

    @Select("SELECT keyword, SUM(search_count) as total_count FROM idc_search_history " +
            "GROUP BY keyword ORDER BY total_count DESC LIMIT #{limit}")
    List<Map<String, Object>> selectHotKeywords(@Param("limit") int limit);

    @Select("SELECT keyword FROM idc_search_history " +
            "WHERE keyword LIKE CONCAT(#{prefix}, '%') " +
            "GROUP BY keyword ORDER BY MAX(search_count) DESC LIMIT #{limit}")
    List<String> selectSuggestions(@Param("prefix") String prefix, @Param("limit") int limit);

    @Select("SELECT keyword FROM idc_search_history " +
            "WHERE user_id = #{userId} " +
            "ORDER BY last_search_time DESC LIMIT #{limit}")
    List<String> selectUserHistory(@Param("userId") Long userId, @Param("limit") int limit);
}
