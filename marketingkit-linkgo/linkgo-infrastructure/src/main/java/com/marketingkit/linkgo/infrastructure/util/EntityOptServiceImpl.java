package com.marketingkit.linkgo.infrastructure.util;

import com.alibaba.fastjson.JSON;
import com.marketingkit.linkgo.domain.auth.dto.auth.MarketingUserDetail;
import com.marketingkit.linkgo.infrastructure.context.OptUser;
import com.marketingkit.linkgo.infrastructure.db.enums.TableCodeEnum;
import com.marketingkit.linkgo.infrastructure.db.mapper.EntityOptLogMapper;
import com.marketingkit.linkgo.infrastructure.db.po.EntityOptLogPO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class EntityOptServiceImpl {

    @Autowired
    OptUser optUser;

    private static HashMap<String, TableCodeEnum> tableHm;

    @Resource
    EntityOptLogMapper entityOptLogMapper;

    public enum EnumLogCRUD {
        Create(1), Update(2);
        public int Value;

        private EnumLogCRUD(int value) {
            this.Value = value;
        }
    }

    @PostConstruct
    void init(){
        tableHm = new HashMap<>();
        for (TableCodeEnum value : TableCodeEnum.values()) {
            tableHm.put(value.getTableEntity(),value);
        }
    }

    private <T> void saveOpt(Long id, T entity, MarketingUserDetail user, TableCodeEnum tableCodeEnum) {
        EntityOptLogPO log = new EntityOptLogPO();
        log.setSourceId(id.toString());
        log.setSourceObj(tableCodeEnum.getTableName());
        log.setSourceEntity(tableCodeEnum.getTableEntity());
        log.setContent(JSON.toJSONString(entity));
        log.setOptType(EnumLogCRUD.Create.Value);
        log.setOptUserId(user.getId().toString());
        log.setOptUserName(user.getUserName());
        log.setCreateTime(LocalDateTime.now());
        entityOptLogMapper.insert(log);

    }

    private <T> void updateOpt(Long id,T newEntity, T oldEntity, MarketingUserDetail user, TableCodeEnum tableCodeEnum) {
        Class c = newEntity.getClass();
        List<Field> fields = getOpenFields(c);
        Date date = new Date();
            StringBuilder info = new StringBuilder();
            for (Field f : fields) {
                f.setAccessible(true);
                Object newValue = null;
                try {
                    newValue = f.get(newEntity) == null ? null : f.get(newEntity);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
                Object oldValue = null;
                //In modification case, if values are equal, don't record
                if (oldEntity != null) {
                    try {
                        oldValue = f.get(oldEntity) == null ? null : f.get(oldEntity);
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    }
                    //Don't record if new value is null
                    if (newValue == null) {
                        continue;
                    }
                    //If both are not null, compare the specific values
                    if (newValue != null && oldValue != null) {
                        if (!newValue.equals(oldValue)) {
                            info.append(String.format("[%s]=[%s]->[%s]\r\n"
                                    , f.getName()
                                    , oldValue.toString()
                                    , newValue.toString()));
                        }
                    }

                    //If one is null and one is not null, need to record
                    if (newValue != null && oldValue == null) {
                        info.append(String.format("[%s]=[null]->[%s]\r\n"
                                , f.getName()
                                , newValue.toString()));
                    }
                }
            }
            EntityOptLogPO log = new EntityOptLogPO();
            log.setSourceId(id.toString());
            log.setSourceObj(tableCodeEnum.getTableName());
            log.setSourceEntity(tableCodeEnum.getTableEntity());
            log.setContent(info.toString());
            log.setOptType(EnumLogCRUD.Update.Value);
            log.setOptUserId(user.getId().toString());
            log.setOptUserName(user.getUserName());
            log.setCreateTime(LocalDateTime.now());
            entityOptLogMapper.insert(log);
    }


    /**
     * Operation log: if oldEntity is null, record as new creation log, otherwise as modification log
     * @param id ID of the current operation object
     * @param newEntity Object after modification
     * @param oldEntity Object before modification
     * @param <T>
     */
    public <T> void writeOptLog(Long id,T newEntity, T oldEntity){
        String simpleName = newEntity.getClass().getSimpleName();
        TableCodeEnum tableCodeEnum = tableHm.get(simpleName);
        if(tableCodeEnum == null){
            return;
        }
        if(oldEntity == null){
            saveOpt(id,newEntity,optUser.getUserDetail(),tableCodeEnum);
        }else{
            updateOpt(id,newEntity,oldEntity,optUser.getUserDetail(),tableCodeEnum);
        }
    }

    private static List<Field> getOpenFields(Class cl) {
        List<Field> fields = new ArrayList<>();
        //Add all fields defined by the class itself: public, protected, private
        fields.addAll(Arrays.asList(cl.getDeclaredFields()));
        Class superClass = cl.getSuperclass();
        while (superClass != null && !"java.lang.object".equals(superClass.getName().toLowerCase())) {
            //Add parent class public, protected fields
            fields.addAll(Arrays.asList(superClass.getFields()));
            superClass = superClass.getSuperclass();
        }
        return fields;
    }
}
