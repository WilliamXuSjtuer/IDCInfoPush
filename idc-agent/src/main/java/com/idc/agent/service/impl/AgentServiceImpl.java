package com.idc.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.idc.admin.entity.IdcInfo;
import com.idc.admin.entity.IdcTag;
import com.idc.agent.dto.AgentSearchResponse;
import com.idc.agent.dto.IdcSearchResult;
import com.idc.agent.dto.SearchConditionDTO;
import com.idc.agent.entity.IdcSearchTask;
import com.idc.agent.mapper.IdcInfoAgentMapper;
import com.idc.agent.mapper.IdcSearchTaskMapper;
import com.idc.agent.service.IAgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AgentServiceImpl implements IAgentService {

    private static final Map<String, String> INTENT_PATTERNS = new LinkedHashMap<>();
    private static final Map<String, String> CITY_MAPPING = new LinkedHashMap<>();
    
    static {
        INTENT_PATTERNS.put("(北京|上海|广州|深圳|成都|杭州|南京|武汉|西安|重庆|天津|苏州|郑州|长沙|济南|青岛|大连|沈阳|哈尔滨|合肥|福州|厦门|南昌|昆明|南宁|贵阳|石家庄|太原|兰州|乌鲁木齐|拉萨|呼和浩特|银川|西宁|海口|三亚|长春)", "LOCATION");
        INTENT_PATTERNS.put("(数据|IDC|机房|数据中心|服务器|机柜|托管|云服务|云计算)", "TYPE");
        INTENT_PATTERNS.put("(价格|费用|成本|报价|便宜|优惠)", "PRICE");
        INTENT_PATTERNS.put("(联系方式|电话|联系人|地址|联系)", "CONTACT");
        INTENT_PATTERNS.put("(带宽|网络|电力|机柜|配置|规格)", "RESOURCE");
        
        CITY_MAPPING.put("北京", "北京市");
        CITY_MAPPING.put("上海", "上海市");
        CITY_MAPPING.put("广州", "广东省");
        CITY_MAPPING.put("深圳", "广东省");
        CITY_MAPPING.put("成都", "四川省");
        CITY_MAPPING.put("杭州", "浙江省");
        CITY_MAPPING.put("南京", "江苏省");
        CITY_MAPPING.put("武汉", "湖北省");
        CITY_MAPPING.put("西安", "陕西省");
        CITY_MAPPING.put("重庆", "重庆市");
        CITY_MAPPING.put("天津", "天津市");
        CITY_MAPPING.put("苏州", "江苏省");
    }

    @Autowired
    private IdcSearchTaskMapper taskMapper;

    @Autowired
    private IdcInfoAgentMapper idcInfoMapper;

    @Override
    public IdcSearchTask createSearchTask(String keyword, Long userId) {
        IdcSearchTask task = new IdcSearchTask();
        task.setKeyword(keyword);
        task.setTaskType(1);
        task.setStatus(0);
        task.setUserId(userId);
        task.setCreateTime(LocalDateTime.now());
        taskMapper.insert(task);
        return task;
    }

    @Override
    public IdcSearchTask getTaskById(Long id) {
        return taskMapper.selectById(id);
    }

    @Override
    public List<IdcSearchTask> getTasksByUserId(Long userId) {
        return taskMapper.selectList(new LambdaQueryWrapper<IdcSearchTask>()
                .eq(IdcSearchTask::getUserId, userId)
                .orderByDesc(IdcSearchTask::getCreateTime));
    }

    @Override
    public AgentSearchResponse executeSearch(String keyword, Long userId) {
        long startTime = System.currentTimeMillis();
        AgentSearchResponse response = new AgentSearchResponse();
        response.setKeyword(keyword);
        
        IdcSearchTask task = createSearchTask(keyword, userId);
        response.setTaskId(task.getId());
        
        task.setStatus(1);
        task.setStartTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        try {
            List<String> intents = parseKeywordIntent(keyword);
            response.setIntents(intents);
            
            SearchConditionDTO condition = buildSearchCondition(keyword, intents);
            response.setSearchStrategy(buildSearchStrategy(intents));
            
            List<IdcInfo> idcList = searchIdcInfo(condition);
            
            List<IdcSearchResult> results = convertToResults(idcList, keyword, intents);
            
            results = intelligentSort(results, intents, keyword);
            
            response.setResults(results);
            response.setTotal(results.size());
            
            StringBuilder resultBuilder = new StringBuilder();
            resultBuilder.append("搜索完成，找到 ").append(results.size()).append(" 条相关结果\n");
            resultBuilder.append("识别意图: ").append(String.join(", ", intents)).append("\n");
            if (!results.isEmpty()) {
                resultBuilder.append("推荐结果:\n");
                for (int i = 0; i < Math.min(3, results.size()); i++) {
                    IdcSearchResult r = results.get(i);
                    resultBuilder.append((i + 1)).append(". ").append(r.getName())
                            .append(" (相关度: ").append(String.format("%.1f", r.getRelevanceScore())).append(")\n");
                }
            }
            task.setResult(resultBuilder.toString());
            task.setStatus(2);
        } catch (Exception e) {
            task.setStatus(3);
            task.setResult("搜索任务执行失败: " + e.getMessage());
        }
        
        task.setEndTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        response.setExecuteTime(System.currentTimeMillis() - startTime);
        return response;
    }

    @Override
    public void executeSearchTask(Long taskId) {
        IdcSearchTask task = getTaskById(taskId);
        if (task == null) {
            return;
        }
        task.setStatus(1);
        task.setStartTime(LocalDateTime.now());
        taskMapper.updateById(task);
        try {
            List<String> intents = parseKeywordIntent(task.getKeyword());
            SearchConditionDTO condition = buildSearchCondition(task.getKeyword(), intents);
            List<IdcInfo> idcList = searchIdcInfo(condition);
            List<IdcSearchResult> results = convertToResults(idcList, task.getKeyword(), intents);
            results = intelligentSort(results, intents, task.getKeyword());
            
            StringBuilder resultBuilder = new StringBuilder();
            resultBuilder.append("搜索完成，找到 ").append(results.size()).append(" 条相关结果\n");
            resultBuilder.append("识别意图: ").append(String.join(", ", intents)).append("\n");
            if (!results.isEmpty()) {
                resultBuilder.append("推荐结果:\n");
                for (int i = 0; i < Math.min(5, results.size()); i++) {
                    IdcSearchResult r = results.get(i);
                    resultBuilder.append((i + 1)).append(". ").append(r.getName())
                            .append(" - ").append(r.getCity() != null ? r.getCity() : "")
                            .append(" (相关度: ").append(String.format("%.1f", r.getRelevanceScore())).append(")\n");
                }
            }
            task.setResult(resultBuilder.toString());
            task.setStatus(2);
        } catch (Exception e) {
            task.setStatus(3);
            task.setResult("搜索任务执行失败: " + e.getMessage());
        }
        task.setEndTime(LocalDateTime.now());
        taskMapper.updateById(task);
    }

    @Override
    public void cancelTask(Long taskId) {
        IdcSearchTask task = getTaskById(taskId);
        if (task != null && task.getStatus() == 1) {
            task.setStatus(4);
            task.setEndTime(LocalDateTime.now());
            taskMapper.updateById(task);
        }
    }

    @Override
    public List<String> parseKeywordIntent(String keyword) {
        List<String> intents = new ArrayList<>();
        if (keyword == null || keyword.isEmpty()) {
            return intents;
        }
        for (Map.Entry<String, String> entry : INTENT_PATTERNS.entrySet()) {
            Pattern pattern = Pattern.compile(entry.getKey(), Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(keyword);
            if (matcher.find()) {
                intents.add(entry.getValue());
            }
        }
        if (keyword.contains("最新") || keyword.contains("最近") || keyword.contains("新")) {
            intents.add("LATEST");
        }
        if (keyword.contains("推荐") || keyword.contains("最好") || keyword.contains("优质") || keyword.contains("靠谱")) {
            intents.add("RECOMMEND");
        }
        return intents;
    }

    private SearchConditionDTO buildSearchCondition(String keyword, List<String> intents) {
        SearchConditionDTO condition = new SearchConditionDTO();
        condition.setKeyword(extractSearchKeyword(keyword, intents));
        
        for (String intent : intents) {
            if ("LOCATION".equals(intent)) {
                String city = extractCity(keyword);
                if (city != null) {
                    condition.setCity(city);
                }
            }
            if ("RECOMMEND".equals(intent)) {
                condition.setMinScore(70);
                condition.setRecommend(true);
            }
            if ("LATEST".equals(intent)) {
                condition.setLatest(true);
                condition.setSortBy("updateTime");
            }
        }
        
        return condition;
    }

    private String extractSearchKeyword(String keyword, List<String> intents) {
        String result = keyword;
        for (Map.Entry<String, String> entry : INTENT_PATTERNS.entrySet()) {
            result = result.replaceAll(entry.getKey(), " ");
        }
        result = result.replaceAll("(最新|最近|推荐|最好|优质|靠谱)", " ");
        return result.trim().replaceAll("\\s+", " ");
    }

    private String extractCity(String keyword) {
        for (Map.Entry<String, String> entry : CITY_MAPPING.entrySet()) {
            if (keyword.contains(entry.getKey())) {
                return entry.getKey();
            }
        }
        return null;
    }

    private List<IdcInfo> searchIdcInfo(SearchConditionDTO condition) {
        LambdaQueryWrapper<IdcInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(condition.getKeyword())) {
            String kw = condition.getKeyword().trim();
            wrapper.and(w -> w
                .like(IdcInfo::getName, kw)
                .or().like(IdcInfo::getAddress, kw)
                .or().like(IdcInfo::getContactName, kw)
                .or().like(IdcInfo::getDescription, kw)
                .or().like(IdcInfo::getProvince, kw)
                .or().like(IdcInfo::getCity, kw)
            );
        }
        
        if (StringUtils.hasText(condition.getProvince())) {
            wrapper.eq(IdcInfo::getProvince, condition.getProvince());
        }
        if (StringUtils.hasText(condition.getCity())) {
            wrapper.and(w -> w
                .eq(IdcInfo::getCity, condition.getCity())
                .or().like(IdcInfo::getAddress, condition.getCity())
            );
        }
        
        if (condition.getMinScore() != null) {
            wrapper.ge(IdcInfo::getReliabilityScore, condition.getMinScore());
        }
        
        if (Boolean.TRUE.equals(condition.getLatest())) {
            LocalDateTime weekAgo = LocalDateTime.now().minus(7, ChronoUnit.DAYS);
            wrapper.ge(IdcInfo::getUpdateTime, weekAgo);
        }
        
        if (Boolean.TRUE.equals(condition.getRecommend())) {
            wrapper.orderByDesc(IdcInfo::getReliabilityScore);
        } else {
            wrapper.orderByDesc(IdcInfo::getReliabilityScore);
        }
        
        return idcInfoMapper.selectList(wrapper);
    }

    private List<IdcSearchResult> convertToResults(List<IdcInfo> idcList, String keyword, List<String> intents) {
        return idcList.stream().map(idc -> {
            IdcSearchResult result = new IdcSearchResult();
            result.setId(idc.getId());
            result.setName(idc.getName());
            result.setAddress(idc.getAddress());
            result.setProvince(idc.getProvince());
            result.setCity(idc.getCity());
            result.setDistrict(idc.getDistrict());
            result.setContactName(idc.getContactName());
            result.setContactPhone(idc.getContactPhone());
            result.setContactEmail(idc.getContactEmail());
            result.setWebsite(idc.getWebsite());
            result.setDescription(idc.getDescription());
            result.setLatitude(idc.getLatitude());
            result.setLongitude(idc.getLongitude());
            result.setReliabilityScore(idc.getReliabilityScore());
            result.setStatus(idc.getStatus());
            result.setSource(idc.getSource());
            
            double relevance = calculateRelevance(idc, keyword, intents);
            result.setRelevanceScore(relevance);
            result.setMatchReason(generateMatchReason(idc, keyword, intents));
            
            return result;
        }).collect(Collectors.toList());
    }

    private double calculateRelevance(IdcInfo idc, String keyword, List<String> intents) {
        double score = 0.0;
        String kw = keyword.toLowerCase();
        String name = idc.getName() != null ? idc.getName().toLowerCase() : "";
        String address = idc.getAddress() != null ? idc.getAddress().toLowerCase() : "";
        String desc = idc.getDescription() != null ? idc.getDescription().toLowerCase() : "";
        
        if (name.contains(kw)) {
            score += 40.0;
        } else if (name.contains(kw.substring(0, Math.min(2, kw.length())))) {
            score += 20.0;
        }
        
        if (address.contains(kw) || address.contains(extractCity(kw) != null ? extractCity(kw) : "")) {
            score += 25.0;
        }
        
        if (desc.contains(kw)) {
            score += 15.0;
        }
        
        if (idc.getReliabilityScore() != null) {
            score += idc.getReliabilityScore() * 0.2;
        }
        
        for (String intent : intents) {
            switch (intent) {
                case "LOCATION":
                    String city = extractCity(kw);
                    if (city != null && (idc.getCity() != null && idc.getCity().contains(city))) {
                        score += 15.0;
                    }
                    break;
                case "CONTACT":
                    if (idc.getContactPhone() != null || idc.getContactEmail() != null) {
                        score += 10.0;
                    }
                    break;
                case "RECOMMEND":
                    if (idc.getReliabilityScore() != null && idc.getReliabilityScore() >= 80) {
                        score += 20.0;
                    }
                    break;
                case "LATEST":
                    if (idc.getUpdateTime() != null) {
                        long days = ChronoUnit.DAYS.between(idc.getUpdateTime(), LocalDateTime.now());
                        if (days <= 7) {
                            score += 15.0;
                        } else if (days <= 30) {
                            score += 5.0;
                        }
                    }
                    break;
            }
        }
        
        return Math.min(100.0, score);
    }

    private String generateMatchReason(IdcInfo idc, String keyword, List<String> intents) {
        List<String> reasons = new ArrayList<>();
        
        if (idc.getName() != null && keyword != null && idc.getName().toLowerCase().contains(keyword.toLowerCase())) {
            reasons.add("名称匹配");
        }
        if (idc.getCity() != null && keyword != null && keyword.contains(idc.getCity())) {
            reasons.add("地区匹配");
        }
        if (intents.contains("RECOMMEND") && idc.getReliabilityScore() != null && idc.getReliabilityScore() >= 80) {
            reasons.add("高可靠性评分");
        }
        if (intents.contains("CONTACT") && (idc.getContactPhone() != null || idc.getContactEmail() != null)) {
            reasons.add("有联系方式");
        }
        
        return reasons.isEmpty() ? "综合匹配" : String.join("、", reasons);
    }

    private List<IdcSearchResult> intelligentSort(List<IdcSearchResult> results, List<String> intents, String keyword) {
        Comparator<IdcSearchResult> comparator;
        
        if (intents.contains("RECOMMEND")) {
            comparator = Comparator.comparing(IdcSearchResult::getRelevanceScore, Comparator.reverseOrder())
                    .thenComparing(r -> r.getReliabilityScore() != null ? r.getReliabilityScore() : 0, Comparator.reverseOrder());
        } else if (intents.contains("LATEST")) {
            comparator = Comparator.comparing(IdcSearchResult::getRelevanceScore, Comparator.reverseOrder());
        } else {
            comparator = Comparator.comparing(IdcSearchResult::getRelevanceScore, Comparator.reverseOrder())
                    .thenComparing(r -> r.getReliabilityScore() != null ? r.getReliabilityScore() : 0, Comparator.reverseOrder());
        }
        
        return results.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    private String buildSearchStrategy(List<String> intents) {
        if (intents.isEmpty()) {
            return "综合搜索：按相关性和可靠性评分排序";
        }
        
        List<String> strategies = new ArrayList<>();
        for (String intent : intents) {
            switch (intent) {
                case "LOCATION":
                    strategies.add("地区筛选");
                    break;
                case "TYPE":
                    strategies.add("类型匹配");
                    break;
                case "PRICE":
                    strategies.add("价格优先");
                    break;
                case "CONTACT":
                    strategies.add("联系方式优先");
                    break;
                case "RESOURCE":
                    strategies.add("资源配置筛选");
                    break;
                case "LATEST":
                    strategies.add("最新数据优先");
                    break;
                case "RECOMMEND":
                    strategies.add("高可靠性优先");
                    break;
            }
        }
        
        return "智能搜索策略：" + String.join(" + ", strategies);
    }

    private String getSearchSuggestion(String intent) {
        return switch (intent) {
            case "LOCATION" -> "按地区筛选，可指定具体城市";
            case "TYPE" -> "按类型筛选，可指定数据中心类型";
            case "PRICE" -> "按价格范围筛选，可指定预算";
            case "CONTACT" -> "筛选有完整联系方式的IDC";
            case "RESOURCE" -> "按资源规格筛选，如带宽、机柜数量";
            case "LATEST" -> "按更新时间排序，获取最新数据";
            case "RECOMMEND" -> "按可靠性评分排序，获取推荐数据";
            default -> "综合搜索";
        };
    }
}
