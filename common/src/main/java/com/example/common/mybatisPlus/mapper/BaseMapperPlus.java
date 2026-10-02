package com.example.common.mybatisPlus.mapper;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ReflectionKit;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.example.common.core.utils.BeanCopyUtils;
import org.apache.ibatis.logging.Log;
import org.apache.ibatis.logging.LogFactory;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 自定义 Mapper 接口, 实现 自定义扩展
 *
 * @param <M> mapper 泛型
 * @param <T> table 泛型
 */
@SuppressWarnings("unchecked")
public interface BaseMapperPlus<M, T> extends BaseMapper<T> {

    Log log = LogFactory.getLog(BaseMapperPlus.class);

    default Class<T> currentModelClass() {
        return (Class<T>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseMapperPlus.class, 1);
    }

    default Class<M> currentMapperClass() {
        return (Class<M>) ReflectionKit.getSuperClassGenericType(this.getClass(), BaseMapperPlus.class, 0);
    }

    default List<T> selectList() {
        return this.selectList(new QueryWrapper<>());
    }

    /**
     * 批量插入
     */
    default boolean insertBatch(Collection<T> entityList) {
        return Db.saveBatch(entityList);
    }

    /**
     * 批量更新
     */
    default boolean updateBatchById(Collection<T> entityList) {
        return Db.updateBatchById(entityList);
    }

    /**
     * 批量插入或更新
     */
    default boolean insertOrUpdateBatch(Collection<T> entityList) {
        return Db.saveOrUpdateBatch(entityList);
    }

    /**
     * 批量插入(包含限制条数)
     */
    default boolean insertBatch(Collection<T> entityList, int batchSize) {
        return Db.saveBatch(entityList, batchSize);
    }

    /**
     * 批量更新(包含限制条数)
     */
    default boolean updateBatchById(Collection<T> entityList, int batchSize) {
        return Db.updateBatchById(entityList, batchSize);
    }

    /**
     * 批量插入或更新(包含限制条数)
     */
    default boolean insertOrUpdateBatch(Collection<T> entityList, int batchSize) {
        return Db.saveOrUpdateBatch(entityList, batchSize);
    }

    /**
     * 插入或更新
     */
    default boolean insertOrUpdate(T entity) {
        return Db.saveOrUpdate(entity);
    }

    /**
     * 根据 ID 查询
     */
    default <C> C selectVoById(Serializable id, Class<C> voClass) {
        T obj = this.selectById(id);
        if (ObjectUtil.isNull(obj)) {
            return null;
        }
        return BeanCopyUtils.copy(obj, voClass);
    }

    /**
     * 查询（根据ID 批量查询）
     */
    default <C> List<C> selectVoBatchIds(Collection<? extends Serializable> idList, Class<C> voClass) {
        List<T> list = this.selectBatchIds(idList);
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList();
        }
        return BeanCopyUtils.copyList(list, voClass);
    }

    /**
     * 查询（根据 columnMap 条件）
     */
    default <C> List<C> selectVoByMap(Map<String, Object> map, Class<C> voClass) {
        List<T> list = this.selectByMap(map);
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList();
        }
        return BeanCopyUtils.copyList(list, voClass);
    }

    /**
     * 根据 entity 条件，查询一条记录
     */
    default <C> C selectVoOne(Wrapper<T> wrapper, Class<C> voClass) {
        T obj = this.selectOne(wrapper);
        if (ObjectUtil.isNull(obj)) {
            return null;
        }
        return BeanCopyUtils.copy(obj, voClass);
    }

    /**
     * 根据 entity 条件，查询全部记录
     */
    default <C> List<C> selectVoList(Wrapper<T> wrapper, Class<C> voClass) {
        List<T> list = this.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList();
        }
        return BeanCopyUtils.copyList(list, voClass);
    }

    /**
     * 分页查询
     */
    default <C, P extends IPage<C>> P selectVoPage(IPage<T> page, Wrapper<T> wrapper, Class<C> voClass) {
        IPage<T> pageData = this.selectPage(page, wrapper);
        IPage<C> voPage = new Page<>(pageData.getCurrent(), pageData.getSize(), pageData.getTotal());
        if (CollUtil.isEmpty(pageData.getRecords())) {
            return (P) voPage;
        }
        voPage.setRecords(BeanCopyUtils.copyList(pageData.getRecords(), voClass));
        return (P) voPage;
    }

    /**
     * 按单个字段查询列表
     */
    default List<T> findByPropertyList(SFunction<T, ?> colum, Object value) {
        LambdaQueryWrapper<T> lqw = Wrappers.lambdaQuery();
        if(value != null){
            lqw.eq(colum,value);
        }else{
            lqw.isNull(colum).or().eq(colum,"");
        }
        return this.selectList(lqw);
    }

    /**
     * 按单个字段查询列表，并转为自定义实体
     */
    default <C> List<C> findByPropertyVoList(SFunction<T, ?> colum, Object value, Class<C> voClass) {
        LambdaQueryWrapper<T> lqw = Wrappers.lambdaQuery();
        if(value != null){
            lqw.eq(colum,value);
        }else{
            lqw.isNull(colum).or().eq(colum,"");
        }
        List<T> list = this.selectList(lqw);
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList();
        }
        return BeanCopyUtils.copyList(list, voClass);
    }

    /**
     * 按单个字段查询列表，并排序
     */
    default List<T> findByPropertyOrderbyList(SFunction<T, ?> colum, Object value, SFunction<T, ?> orderColum, boolean isAsc) {
        LambdaQueryWrapper<T> lqw = Wrappers.lambdaQuery();
        if(value != null){
            lqw.eq(colum,value);
        }else{
            lqw.isNull(colum).or().eq(colum,"");
        }
        if(isAsc){
            lqw.orderByAsc(orderColum);
        }else{
            lqw.orderByDesc(orderColum);
        }
        return this.selectList(lqw);
    }

    /**
     * 按单个字段查询列表，并排序，并转为自定义实体
     */
    default <C> List<C> findByPropertyVoOrderbyList(SFunction<T, ?> colum, Object value, SFunction<T, ?> orderColum, boolean isAsc, Class<C> voClass) {
        LambdaQueryWrapper<T> lqw = Wrappers.lambdaQuery();
        if(value != null){
            lqw.eq(colum,value);
        }else{
            lqw.isNull(colum).or().eq(colum,"");
        }
        if(isAsc){
            lqw.orderByAsc(orderColum);
        }else{
            lqw.orderByDesc(orderColum);
        }
        List<T> list = this.selectList(lqw);
        if (CollUtil.isEmpty(list)) {
            return CollUtil.newArrayList();
        }
        return BeanCopyUtils.copyList(list, voClass);
    }

    /**
     * 按单个字段查询一条记录
     */
    default T findByPropertyOne(SFunction<T, ?> colum, Object value) {
        LambdaQueryWrapper<T> lqw = Wrappers.lambdaQuery();
        if(value != null){
            lqw.eq(colum,value);
        }else{
            lqw.isNull(colum).or().eq(colum,"");
        }
        return this.selectOne(lqw);
    }

    /**
     * 按单个字段查询一条记录，并转为自定义实体
     */
    default <C> C findByPropertyVoOne(SFunction<T, ?> colum, Object value, Class<C> voClass) {
        LambdaQueryWrapper<T> lqw = Wrappers.lambdaQuery();
        if(value != null){
            lqw.eq(colum,value);
        }else{
            lqw.isNull(colum).or().eq(colum,"");
        }
        T obj = this.selectOne(lqw);
        if (ObjectUtil.isNull(obj)) {
            return null;
        }
        return BeanCopyUtils.copy(obj, voClass);
    }

    /**
     * 按单个字段删除表数据
     */
    default int deleteByColum(SFunction<T, ?> colum, Object value) {
        LambdaQueryWrapper<T> lqw = Wrappers.lambdaQuery();
        if(value != null){
            lqw.eq(colum,value);
        }else{
            lqw.isNull(colum).or().eq(colum,"");
        }
        return this.delete(lqw);
    }
}
