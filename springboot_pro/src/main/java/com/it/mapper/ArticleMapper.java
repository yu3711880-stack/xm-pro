package com.it.mapper;

import com.it.entity.Article;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

public interface ArticleMapper {


    List<Article> selectAll(Article article);


    void insert(Article article);

    @Select("select * from `article` where id=#{id}")
    Article selectById(Integer id);

    /** 员工改稿：改完回到待审核，同时清掉上次的驳回意见与发布时间 */
    int updateMine(Article article);

    /** 员工删自己的稿：只有待审核 / 已驳回能删，SQL 里同时校验归属 */
    @Delete("delete from `article` where id=#{id} and author_id=#{authorId} and status in (0,2)")
    int deleteMine(@Param("id") Integer id, @Param("authorId") Integer authorId);

    @Select("select count(*) from `article` where status = 1 and time like CONCAT('%',#{date},'%')")
    Integer selectCountByDate(String date);

    @Select("select count(*) from `article`")
    Integer countAll();

    @Select("select count(*) from `article` where status = #{status}")
    Integer countByStatus(Integer status);

    /**
     * 首页只取标题等信息，不查 content 富文本；只看已通过（已发布）的文章
     */
    @Select("select id, title, img, description, time, author_name from `article` " +
            "where status = 1 order by time desc limit #{limit}")
    List<Article> selectLatest(Integer limit);

    /** 审核通过：设置发布时间与审核时间 */
    int approve(@Param("id") Integer id, @Param("reviewTime") LocalDateTime reviewTime);

    int reject(@Param("id") Integer id, @Param("reason") String reason,
               @Param("reviewTime") LocalDateTime reviewTime);

    /**
     * 阅读量刷库：把 Redis 里攒下的增量累加到 pv 上。
     * 用 pv = pv + #{delta} 而不是读出来再写，避免并发丢更新。
     */
    @Update("update `article` set pv = pv + #{delta} where id = #{id}")
    int increasePv(@Param("id") Integer id, @Param("delta") Long delta);

    /** 热榜回表：只取已发布的，批量的，避免逐条查库 */
    List<Article> selectApprovedByIds(@Param("ids") List<Integer> ids);

    /** 查某员工最近一段时间提交的文章（重复投稿检测用，只查重复判定需要的字段） */
    @Select("select id, title, content, create_time from `article` " +
            "where author_id = #{authorId} and create_time >= #{since} order by id desc")
    List<Article> selectRecentByAuthor(@Param("authorId") Integer authorId,
                                       @Param("since") LocalDateTime since);
}
