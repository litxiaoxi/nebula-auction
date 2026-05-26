package cn.litx.user.service;

import cn.litx.user.domain.Address;
import cn.litx.user.mapper.AddressMapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService extends ServiceImpl<AddressMapper, Address> {

    public List<Address> listByUserId(Long userId) {
        return this.lambdaQuery()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getCreateTime)
                .list();
    }

    @Transactional
    public void saveOrUpdateAddress(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            this.clearDefault(address.getUserId());
        }
        super.saveOrUpdate(address);
    }

    @Transactional
    public void deleteById(Long id, Long userId) {
        this.lambdaUpdate()
                .eq(Address::getId, id)
                .eq(Address::getUserId, userId)
                .remove();
    }

    @Transactional
    public void setDefault(Long id, Long userId) {
        LambdaUpdateWrapper<Address> clearWrapper = new LambdaUpdateWrapper<>();
        clearWrapper.eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, 1)
                .set(Address::getIsDefault, 0);
        this.baseMapper.update(null, clearWrapper);

        LambdaUpdateWrapper<Address> setWrapper = new LambdaUpdateWrapper<>();
        setWrapper.eq(Address::getId, id)
                .eq(Address::getUserId, userId)
                .set(Address::getIsDefault, 1);
        this.baseMapper.update(null, setWrapper);
    }

    private void clearDefault(Long userId) {
        LambdaUpdateWrapper<Address> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, 1)
                .set(Address::getIsDefault, 0);
        this.baseMapper.update(null, wrapper);
    }
}
