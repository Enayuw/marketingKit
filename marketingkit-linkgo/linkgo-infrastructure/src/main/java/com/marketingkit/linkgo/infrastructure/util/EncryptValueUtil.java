package com.marketingkit.linkgo.infrastructure.util;

import cn.hutool.core.util.ObjectUtil;
import com.marketingkit.common.utils.DynaCipherMaker;
import com.marketingkit.common.utils.Sha256Util;
import com.marketingkit.linkgo.infrastructure.db.dto.EncryptResult;
import com.marketingkit.linkgo.infrastructure.db.enums.SensitiveEncryptTypeEnum;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

/**
 * packageName com.marketingkit.linkgo.infrastructure.util
 *
 * @author allen.lee
 * @className EncryptValueUtil
 * @date 2025/4/18
 * @description TODO
 */
@Component
public class EncryptValueUtil {

    public EncryptResult buildEncryptValue(String value, SensitiveEncryptTypeEnum type) {
        if (ObjectUtil.isEmpty(value)) {
            return new EncryptResult("", "");
        }

        String decode;
        String md5;
        String sha256;
        switch (type) {
            case CELL:
            case CUST_NUM:
            case NAME:
            case ID:
                decode = DynaCipherMaker.getInstance().decode(value);
                md5 = DigestUtils.md5DigestAsHex(decode.getBytes());
                sha256 = Sha256Util.getSHA256Encrypt(decode);
                break;
            default:
                throw new IllegalArgumentException("Unsupported encrypt type: " + type);
        }

        return new EncryptResult(md5, sha256);
    }
}
