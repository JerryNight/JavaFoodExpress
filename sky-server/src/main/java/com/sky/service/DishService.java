package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

/**
 * ClassName: DishService
 * Description:
 *
 * @Author lyt
 * @Create 2024/9/15 15:13
 * @Version 1.0
 */
public interface DishService {

    public void saveWithFlavor(DishDTO dishDTO);

    PageResult pageQuery(DishPageQueryDTO dto);

    void deleteBatch(List<Long> ids);

    DishVO getByIdWithFlavor(Long id);

    void updateWithFalvor(DishDTO dishDTO);

    List<DishVO> listWithFlavor(Dish dish);

    List<Dish> list(Long categoryId);

    void startOrStop(Integer status, Long id);
}
