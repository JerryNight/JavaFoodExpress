package com.sky.service.impl;

import com.alibaba.druid.support.spring.stat.annotation.Stat;
import com.sky.annotation.ExecutionTime;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * ClassName: DishServiceImpl
 * Description:
 *
 * @Author lyt
 * @Create 2024/9/15 15:14
 * @Version 1.0
 */
@Service
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    DishMapper dishMapper;

    @Autowired
    SetmealDishMapper setmealDishMapper;

    @Autowired
    DishFlavorMapper dishFlavorMapper;

    @Autowired
    SetmealMapper setmealMapper;

    /**
     * 新增菜品
     * @param dishDTO
     */
    // 由于这个方法需要向多个表插入数据，因为需要使用事务注解。
    @Transactional
    @Override
    public void saveWithFlavor(DishDTO dishDTO) {
        // 1.向菜品表添加1条数据
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.insert(dish);

        // 获取上一步插入操作之后，产生的主键值。需要在mapper.xml中设置useGeneratedKeys=true
        Long id = dish.getId();
        // 2.向口味表添加n条数据
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0){
            flavors.forEach(dishFlavor -> {
                dishFlavor.setDishId(id);
            });
            dishMapper.insertBatch(flavors);
        }

    }

    /**
     * 菜品分页查询
     * @param dto
     * @return
     */
    @Override
    @ExecutionTime
    public PageResult pageQuery(DishPageQueryDTO dto) {
        int skipNum = (dto.getPage() - 1) * dto.getPageSize();
        List<DishVO> list = dishMapper.pageQuery(dto,skipNum);
        long total = dishMapper.pageQueryTotal(dto);
        return new PageResult(total,list);
    }

    @Override
    @ExecutionTime
    public void deleteBatch(List<Long> ids) {
//        for (Long id : ids) {
//            Dish dish = dishMapper.getById(id);
//            if (StatusConstant.ENABLE.equals(dish.getStatus())){
//                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
//            }
//        }
        // 1.判断当前要删的ids里是否有正在售卖的菜品
        List<Integer> statusList = dishMapper.getStatusByIds(ids);
        for (Integer i : statusList) {
            if (StatusConstant.ENABLE.equals(i)){
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        // 2.判断当前要删的ids里是否被套餐关联了
        List<Long> list = setmealDishMapper.getIdByDishIds(ids);
        if (list != null && list.size() > 0){
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        // 3.删除菜品表中的菜品数量
        dishMapper.deleteByIds(ids);
        // 4.删除菜品关联的口味数据
        setmealDishMapper.deleteByDishIds(ids);
    }

    @Override
    @ExecutionTime
    public DishVO getByIdWithFlavor(Long id) {
        Dish dish = dishMapper.getById(id);
        List<DishFlavor> dishFlavors = dishMapper.getFlavorById(id);
        DishVO vo = new DishVO();
        BeanUtils.copyProperties(dish,vo);
        vo.setFlavors(dishFlavors);
        return vo;
    }

    @Override
    @ExecutionTime
    public void updateWithFalvor(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        // 修改菜品基本信息
        dishMapper.update(dish);
        // 删除原有口味数据
        setmealDishMapper.deleteByDishId(dish.getId());
        // 重新插入新的口味数据
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0){
            flavors.forEach(dishFlavor -> {
                dishFlavor.setDishId(dishDTO.getId());
            });
            dishMapper.insertBatch(flavors);
        }
    }

    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        // 根据分类ID查询所有菜品
        List<Dish> dishList = dishMapper.list(dish);
        // 查询所有菜品的口味数据
        ArrayList<DishVO> dishVOArrayList = new ArrayList<>();
        dishList.forEach(d -> {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d, dishVO);
            // 根据菜品查询所有口味
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());
            dishVO.setFlavors(flavors);
            dishVOArrayList.add(dishVO);
        });
        return dishVOArrayList;
    }

    @Override
    public List<Dish> list(Long categoryId) {
        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return dishMapper.list(dish);
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.update(dish);

        // 如果是停售，当前包含这个菜品的所有套餐，都要停售
        if (Objects.equals(status, StatusConstant.DISABLE)) {
            List<Long> dishIds = new ArrayList<>();
            dishIds.add(id);
            // select setmeal_id from setmeal_dish where dish_id in (?,?,?)
            List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(dishIds);
            if (setmealIds != null && setmealIds.size() > 0) {
                for (Long setmealId : setmealIds) {
                    Setmeal setmeal = Setmeal.builder()
                            .id(setmealId)
                            .status(StatusConstant.DISABLE)
                            .build();
                    setmealMapper.update(setmeal);
                }
            }
        }
    }
}
