package com.matai.formula.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.matai.cloud.file.api.client.IMataiCloudFileClient;
import com.matai.cloud.file.api.domain.dto.MataiFileDTO;
import com.matai.core.domain.R;
import com.matai.core.exception.MataiException;
import com.matai.core.util.LoginUtil;
import com.matai.formula.dao.HazardousSubstanceHistoryMapper;
import com.matai.formula.dao.HazardousSubstanceMapper;
import com.matai.formula.pojo.bo.HazardousSubstanceQuery;
import com.matai.formula.pojo.dto.HazardousSubstanceUpdateDto;
import com.matai.formula.pojo.dto.HazardousSubstanceUploadDto;
import com.matai.formula.pojo.entity.HazardousSubstance;
import com.matai.formula.pojo.entity.HazardousSubstanceHistory;
import com.matai.formula.pojo.vo.HazardousSubstanceHistoryVo;
import com.matai.formula.pojo.vo.HazardousSubstanceVo;
import com.matai.formula.service.IHazardousSubstanceService;
import com.matai.formula.util.PageUtil;
import com.matai.sso.api.client.UserClient;
import com.matai.sso.api.dto.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HazardousSubstanceServiceImpl extends ServiceImpl<HazardousSubstanceMapper, HazardousSubstance> implements IHazardousSubstanceService {

    @Value("${minio.storage-bucket-name:formula}")
    private String bucketName;

    private final HazardousSubstanceMapper hazardousSubstanceMapper;
    private final HazardousSubstanceHistoryMapper hazardousSubstanceHistoryMapper;
    private final IMataiCloudFileClient mataiCloudFileClient;
    private final UserClient userClient;

    @Override
    public List<HazardousSubstanceVo> page(HazardousSubstanceQuery query) {
        PageUtil.startPage(query.getPageParam());
        List<HazardousSubstanceVo> list = hazardousSubstanceMapper.selectPageWithCustomer(query);
        if (CollectionUtil.isEmpty(list)) {
            return PageUtil.emptyPage(query.getPageParam());
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upload(HazardousSubstanceUploadDto dto) {
        if (dto == null) {
            throw new MataiException("参数不能为空");
        }
        if (CollectionUtil.isEmpty(dto.getCustomerIds())) {
            throw new MataiException("客户ID列表不能为空");
        }
        if (CollectionUtil.isEmpty(dto.getFiles())) {
            throw new MataiException("文件列表不能为空");
        }

        Long userId = LoginUtil.getLoginUserId();
        String updaterName = getUserName(userId);

        // 遍历客户ID列表
        for (String customerIdStr : dto.getCustomerIds()) {
            // 将字符串类型的客户ID转换为Long类型
            Long customerId;
            try {
                customerId = Long.parseLong(customerIdStr);
            } catch (NumberFormatException e) {
                log.error("客户ID格式错误: {}", customerIdStr, e);
                throw new MataiException("客户ID格式错误: " + customerIdStr);
            }

            // 查询该客户已有的未删除文件列表
            List<HazardousSubstance> existingFiles = hazardousSubstanceMapper.selectList(
                new LambdaQueryWrapper<HazardousSubstance>()
                    .eq(HazardousSubstance::getCustomerId, customerId)
            );

            // 遍历上传文件，按文件名对比：同名覆盖更新，不同名新增
            for (MultipartFile file : dto.getFiles()) {
                String originalFileName = file.getOriginalFilename();
                // 查找同名已有文件
                HazardousSubstance sameNameFile = null;
                if (StrUtil.isNotBlank(originalFileName)) {
                    for (HazardousSubstance existing : existingFiles) {
                        if (originalFileName.equals(existing.getFileName())) {
                            sameNameFile = existing;
                            break;
                        }
                    }
                }

                if (sameNameFile != null) {
                    // 同名文件：覆盖更新（复用update逻辑）
                    HazardousSubstanceUpdateDto updateDto = new HazardousSubstanceUpdateDto();
                    updateDto.setFile(file);
                    updateDto.setDescription(dto.getDescription());
                    update(sameNameFile.getId(), updateDto);
                } else {
                    // 不同名文件：新增
                    uploadNewFile(customerId, file, dto.getDescription(), userId, updaterName);
                }
            }
        }
    }

    private void uploadNewFile(Long customerId, MultipartFile file, String description, Long userId, String updaterName) {
        // 调用文件服务上传文件
        R<MataiFileDTO> uploadResult = mataiCloudFileClient.addFile(file, userId, null, bucketName, null);
        if (uploadResult == null || uploadResult.getData() == null) {
            throw new MataiException("文件上传失败");
        }
        MataiFileDTO fileDto = uploadResult.getData();
        String fileUuid = readFileUuid(fileDto);
        // 优先使用原始文件名，文件服务返回的名字作为备选
        String fileName = StrUtil.isNotBlank(file.getOriginalFilename()) ? file.getOriginalFilename() : readFileName(fileDto);
        if (StrUtil.isBlank(fileUuid)) {
            throw new MataiException("文件上传失败");
        }

        // 插入主表记录
        HazardousSubstance entity = new HazardousSubstance();
        entity.setCustomerId(customerId);
        entity.setFileUuid(fileUuid);
        entity.setFileName(fileName);
        entity.setFileSize(file.getSize());
        entity.setDescription(description);
        entity.setUpdaterName(updaterName);
        entity.setCreateBy(userId);
        entity.setUpdateBy(userId);
        hazardousSubstanceMapper.insert(entity);
        // 首次上传不插入历史表，历史表仅在更新时记录旧版本
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, HazardousSubstanceUpdateDto dto) {
        if (id == null) {
            throw new MataiException("ID不能为空");
        }
        if (dto == null || dto.getFile() == null) {
            throw new MataiException("文件不能为空");
        }

        // 1. 查询主表当前记录
        HazardousSubstance current = hazardousSubstanceMapper.selectById(id);
        if (current == null) {
            throw new MataiException("记录不存在");
        }

        Long userId = LoginUtil.getLoginUserId();
        String updaterName = getUserName(userId);

        // 2. 调用文件服务上传新文件
        R<MataiFileDTO> uploadResult = mataiCloudFileClient.addFile(dto.getFile(), userId, null, bucketName, null);
        if (uploadResult == null || uploadResult.getData() == null) {
            throw new MataiException("文件上传失败");
        }
        MataiFileDTO fileDto = uploadResult.getData();
        String newFileUuid = readFileUuid(fileDto);
        // 优先使用原始文件名，文件服务返回的名字作为备选
        String newFileName = StrUtil.isNotBlank(dto.getFile().getOriginalFilename()) ? dto.getFile().getOriginalFilename() : readFileName(fileDto);
        if (StrUtil.isBlank(newFileUuid)) {
            throw new MataiException("文件上传失败");
        }

        // 3. 将主表当前记录插入历史表
        HazardousSubstanceHistory history = new HazardousSubstanceHistory();
        history.setCustomerId(current.getCustomerId());
        history.setSubstanceId(current.getId());
        history.setFileUuid(current.getFileUuid());
        history.setFileName(current.getFileName());
        history.setFileSize(current.getFileSize());
        history.setDescription(current.getDescription());
        history.setUpdaterName(current.getUpdaterName());
        history.setCreateBy(current.getCreateBy());
        history.setUpdateBy(userId);
        hazardousSubstanceHistoryMapper.insert(history);

        // 4. 更新主表记录（只更新需要修改的字段，避免覆盖 create_time）
        hazardousSubstanceMapper.update(null,
            new LambdaUpdateWrapper<HazardousSubstance>()
                .set(HazardousSubstance::getFileUuid, newFileUuid)
                .set(HazardousSubstance::getFileName, newFileName)
                .set(HazardousSubstance::getFileSize, dto.getFile().getSize())
                .set(HazardousSubstance::getDescription, dto.getDescription())
                .set(HazardousSubstance::getUpdaterName, updaterName)
                .set(HazardousSubstance::getUpdateBy, userId)
                .eq(HazardousSubstance::getId, id)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) {
            throw new MataiException("ID不能为空");
        }

        HazardousSubstance entity = hazardousSubstanceMapper.selectById(id);
        if (entity == null) {
            throw new MataiException("记录不存在");
        }

        Long userId = LoginUtil.getLoginUserId();

        // 逻辑删除主表记录
        hazardousSubstanceMapper.update(null,
            new LambdaUpdateWrapper<HazardousSubstance>()
                .set(HazardousSubstance::getUpdateBy, userId)
                .eq(HazardousSubstance::getId, id)
        );
        hazardousSubstanceMapper.deleteById(id);

        // 逻辑删除历史表记录（按substanceId删除，支持同客户多文件）
        hazardousSubstanceHistoryMapper.update(null,
            new LambdaUpdateWrapper<HazardousSubstanceHistory>()
                .set(HazardousSubstanceHistory::getUpdateBy, userId)
                .eq(HazardousSubstanceHistory::getSubstanceId, entity.getId())
        );
        hazardousSubstanceHistoryMapper.delete(
            new LambdaQueryWrapper<HazardousSubstanceHistory>()
                .eq(HazardousSubstanceHistory::getSubstanceId, entity.getId())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchDelete(List<Long> customerIds) {
        if (CollectionUtil.isEmpty(customerIds)) {
            throw new MataiException("客户ID列表不能为空");
        }

        Long userId = LoginUtil.getLoginUserId();

        // 批量逻辑删除主表记录
        int count = hazardousSubstanceMapper.logicDeleteByCustomerIds(customerIds, userId);

        // 批量逻辑删除历史表记录
        hazardousSubstanceHistoryMapper.logicDeleteByCustomerIds(customerIds, userId);

        return count;
    }

    @Override
    public List<HazardousSubstanceHistoryVo> getHistory(Long substanceId) {
        if (substanceId == null) {
            throw new MataiException("文件记录ID不能为空");
        }

        // 1. 查询主表当前版本
        HazardousSubstance current = hazardousSubstanceMapper.selectById(substanceId);

        // 2. 查询历史表所有版本（按substanceId）
        List<HazardousSubstanceHistoryVo> historyList = hazardousSubstanceHistoryMapper.selectHistoryBySubstanceId(substanceId);
        if (historyList == null) {
            historyList = new ArrayList<>();
        }

        // 3. 合并当前版本和历史版本
        List<HazardousSubstanceHistoryVo> result = new ArrayList<>();
        
        // 添加当前版本(如果存在)
        if (current != null) {
            HazardousSubstanceHistoryVo currentVo = new HazardousSubstanceHistoryVo();
            currentVo.setId(current.getId());
            currentVo.setFileName(current.getFileName());
            currentVo.setStatus("current");
            currentVo.setUpdateTime(current.getUpdateTime());
            currentVo.setUpdaterName(current.getUpdaterName());
            currentVo.setDescription(current.getDescription());
            currentVo.setFileSize(current.getFileSize());
            currentVo.setFileUuid(current.getFileUuid());
            result.add(currentVo);
        }

        // 添加历史版本
        result.addAll(historyList);

        // 4. 计算版本号
        int totalCount = result.size();
        for (int i = 0; i < result.size(); i++) {
            result.get(i).setVersion("V" + (totalCount - i));
        }

        return result;
    }

    private String getUserName(Long userId) {
        try {
            User user = userClient.info(userId);
            if (user != null) {
                return user.getUserName();
            }
        } catch (Exception e) {
            log.warn("获取用户信息失败, userId: {}", userId, e);
        }
        return null;
    }

    /**
     * 按优先级从DTO中读取第一个非空属性值
     */
    private String readFirstNotBlank(MataiFileDTO file, String... propertyNames) {
        if (file == null) {
            return null;
        }
        for (String name : propertyNames) {
            String val = BeanUtil.getProperty(file, name);
            if (StrUtil.isNotBlank(val)) {
                return val;
            }
        }
        return null;
    }

    private String readFileUuid(MataiFileDTO file) {
        return readFirstNotBlank(file, "fileUuid", "uuid", "id");
    }

    private String readFileName(MataiFileDTO file) {
        return readFirstNotBlank(file, "fileName", "name", "filename");
    }
}
