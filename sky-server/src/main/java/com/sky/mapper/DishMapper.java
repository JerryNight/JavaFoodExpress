package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     * 插入菜品数据
     * @param dish
     */
    @AutoFill(OperationType.INSERT)
    void insert(Dish dish);

    void insertBatch(List<DishFlavor> flavors);

    List<DishVO> pageQuery(DishPageQueryDTO dto, int skipNum);


    long pageQueryTotal(DishPageQueryDTO dto);

    @Select("select * from dish where id = ${id}")
    Dish getById(Long id);

    List<Integer> getStatusByIds(List<Long> ids);

    void deleteByIds(List<Long> ids);

    @Select("select * from dish_flavor where dish_id = ${id}")
    List<DishFlavor> getFlavorById(Long id);

    @AutoFill(OperationType.UPDATE)
    void update(Dish dish);

    List<Dish> list(Dish dish);

    List<Dish> getBySetmealId(Long id);
}
