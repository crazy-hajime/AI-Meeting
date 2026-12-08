SET NAMES utf8mb4;

create table if not exists job_posting
(
    id           bigint auto_increment comment '主键ID'
        primary key,
    source       varchar(32)   default 'sma_wiki' not null comment '数据来源：sma_wiki/manual/offershow',
    external_id  varchar(64)                     not null comment '来源内唯一ID（指纹）',
    title        varchar(512)                    null comment '岗位名称',
    company      varchar(255)                    null comment '公司名称',
    city         varchar(512)                    null comment '工作地点',
    salary_min   int                             null comment '最低月薪（K）',
    salary_max   int                             null comment '最高月薪（K）',
    experience   varchar(64)                     null comment '经验要求',
    education    varchar(64)                     null comment '学历要求',
    description  text                            null comment '岗位描述',
    parsed_json  longtext                        null comment '岗位画像JSON',
    skills       varchar(1024)                   null comment '技能标签，逗号分隔',
    batch        varchar(64)                     null comment '招聘批次',
    industry     varchar(64)                     null comment '行业',
    nature       varchar(64)                     null comment '企业性质',
    app_link     varchar(1024)                   null comment '投递链接',
    source_link  varchar(1024)                   null comment '信息来源链接',
    deadline     varchar(64)                     null comment '投递截止日期',
    publish_time datetime                        null comment '发布时间',
    crawl_time   datetime                        null comment '采集时间',
    fingerprint  varchar(64)                     null comment '去重指纹',
    status       varchar(32)  default 'OPEN'     not null comment '状态：OPEN/CLOSED',
    create_time  datetime     default CURRENT_TIMESTAMP null comment '创建时间',
    update_time  datetime     default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    del_flag     tinyint      default 0          not null comment '删除标识：0未删除 1已删除',
    constraint uk_job_source_external
        unique (source, external_id)
)
    comment '岗位信息表' collate = utf8mb4_unicode_ci;

create index idx_job_company
    on job_posting (company);

create index idx_job_publish_time
    on job_posting (publish_time);

create index idx_job_crawl_time
    on job_posting (crawl_time);

create index idx_job_batch
    on job_posting (batch);

create index idx_job_industry
    on job_posting (industry);

create table if not exists job_apply_record
(
    id          bigint auto_increment comment '主键ID'
        primary key,
    user_id     bigint                               not null comment '用户ID',
    job_id      bigint                               not null comment '岗位ID',
    status      varchar(32) default 'SAVED'          not null comment '状态：SAVED/APPLIED/INTERVIEW/OFFER/REJECTED',
    applied_at  datetime                             null comment '投递时间',
    note        varchar(1024)                        null comment '备注',
    create_time datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_time datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    del_flag    tinyint     default 0                not null comment '删除标识：0未删除 1已删除',
    constraint uk_job_apply_user_job
        unique (user_id, job_id)
)
    comment '岗位投递记录表' collate = utf8mb4_unicode_ci;

create index idx_job_apply_job
    on job_apply_record (job_id);

create table if not exists job_match_result
(
    id              bigint auto_increment comment '主键ID'
        primary key,
    user_id         bigint                               not null comment '用户ID',
    job_id          bigint                               not null comment '岗位ID',
    resume_id       bigint                               null comment '简历ID',
    score           int                                  null comment '匹配得分',
    dimensions_json varchar(2048)                        null comment '维度得分JSON',
    reason          text                                 null comment '匹配理由',
    model           varchar(64)                          null comment '评分模型',
    create_time     datetime    default CURRENT_TIMESTAMP null comment '创建时间',
    update_time     datetime    default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '更新时间',
    del_flag        tinyint     default 0                not null comment '删除标识：0未删除 1已删除',
    constraint uk_job_match_user_job
        unique (user_id, job_id)
)
    comment '岗位匹配结果表' collate = utf8mb4_unicode_ci;

create index idx_job_match_score
    on job_match_result (score);
