// ============================================================
// 海外藏中国文物知识管理与服务平台 — 后台管理子系统
// Neo4j 图数据库初始化脚本
// 目标版本: Neo4j 5.x
// ============================================================

// ============================================================
// 第一部分：创建约束（确保数据完整性）
// ============================================================

// 节点唯一性约束
CREATE CONSTRAINT IF NOT EXISTS FOR (a:Artifact) REQUIRE a.id IS UNIQUE;
CREATE CONSTRAINT IF NOT EXISTS FOR (m:Museum) REQUIRE m.id IS UNIQUE;
CREATE CONSTRAINT IF NOT EXISTS FOR (d:Dynasty) REQUIRE d.id IS UNIQUE;
CREATE CONSTRAINT IF NOT EXISTS FOR (ar:Artist) REQUIRE ar.id IS UNIQUE;
CREATE CONSTRAINT IF NOT EXISTS FOR (c:Category) REQUIRE c.name IS UNIQUE;
CREATE CONSTRAINT IF NOT EXISTS FOR (mat:Material) REQUIRE mat.name IS UNIQUE;
CREATE CONSTRAINT IF NOT EXISTS FOR (l:Location) REQUIRE l.id IS UNIQUE;

// ============================================================
// 第二部分：创建索引（加速查询）
// ============================================================

CREATE INDEX IF NOT EXISTS FOR (a:Artifact) ON (a.name);
CREATE INDEX IF NOT EXISTS FOR (a:Artifact) ON (a.status);
CREATE INDEX IF NOT EXISTS FOR (a:Artifact) ON (a.category);
CREATE INDEX IF NOT EXISTS FOR (m:Museum) ON (m.country);
CREATE INDEX IF NOT EXISTS FOR (d:Dynasty) ON (d.start_year);
CREATE INDEX IF NOT EXISTS FOR (ar:Artist) ON (ar.name);

// ============================================================
// 第三部分：创建示例数据节点
// ============================================================

// ---- 博物馆 ----
CREATE (m1:Museum {
    id: 1,
    name: '中国国家博物馆',
    name_en: 'National Museum of China',
    country: '中国',
    city: '北京',
    longitude: 116.397,
    latitude: 39.908,
    website: 'https://www.chnmuseum.cn'
});

CREATE (m2:Museum {
    id: 2,
    name: '大英博物馆',
    name_en: 'The British Museum',
    country: '英国',
    city: '伦敦',
    longitude: -0.127,
    latitude: 51.519,
    website: 'https://www.britishmuseum.org'
});

CREATE (m3:Museum {
    id: 3,
    name: '大都会艺术博物馆',
    name_en: 'The Metropolitan Museum of Art',
    country: '美国',
    city: '纽约',
    longitude: -73.963,
    latitude: 40.779,
    website: 'https://www.metmuseum.org'
});

CREATE (m4:Museum {
    id: 4,
    name: '克利夫兰艺术博物馆',
    name_en: 'Cleveland Museum of Art',
    country: '美国',
    city: '克利夫兰',
    longitude: -81.611,
    latitude: 41.509,
    website: 'https://www.clevelandart.org'
});

// ---- 朝代 ----
CREATE (d1:Dynasty {id: 1, name: '唐代', name_en: 'Tang Dynasty', start_year: 618, end_year: 907});
CREATE (d2:Dynasty {id: 2, name: '宋代', name_en: 'Song Dynasty', start_year: 960, end_year: 1279});
CREATE (d3:Dynasty {id: 3, name: '元代', name_en: 'Yuan Dynasty', start_year: 1271, end_year: 1368});
CREATE (d4:Dynasty {id: 4, name: '明代', name_en: 'Ming Dynasty', start_year: 1368, end_year: 1644});
CREATE (d5:Dynasty {id: 5, name: '清代', name_en: 'Qing Dynasty', start_year: 1636, end_year: 1912});

// ---- 类别 ----
CREATE (c1:Category {name: '瓷器'});
CREATE (c2:Category {name: '书画'});
CREATE (c3:Category {name: '玉器'});
CREATE (c4:Category {name: '青铜'});
CREATE (c5:Category {name: '珐琅'});
CREATE (c6:Category {name: '陶器'});
CREATE (c7:Category {name: '金银器'});

// ---- 材质 ----
CREATE (mat1:Material {name: '陶瓷'});
CREATE (mat2:Material {name: '瓷'});
CREATE (mat3:Material {name: '玉'});
CREATE (mat4:Material {name: '青铜'});
CREATE (mat5:Material {name: '纸本设色'});
CREATE (mat6:Material {name: '银'});
CREATE (mat7:Material {name: '陶'});

// ---- 艺术家 ----
CREATE (ar1:Artist {id: 1, name: '文徵明', birth_year: 1470, death_year: 1559, dynasty: '明代'});
CREATE (ar2:Artist {id: 2, name: '唐寅', birth_year: 1470, death_year: 1524, dynasty: '明代'});
CREATE (ar3:Artist {id: 3, name: '郎世宁', birth_year: 1688, death_year: 1766, dynasty: '清代'});

// ---- 文物 ----
CREATE (a1:Artifact {
    id: 1,
    name: '明嘉靖五彩鱼藻纹盖罐',
    name_en: 'Covered Jar with Fish Design',
    category: '瓷器',
    material: '陶瓷',
    era_detail: '嘉靖 (1522-1566)',
    height_cm: 46.0,
    diameter_cm: 19.3,
    description: '此罐通体绘五彩鱼藻纹，盖面饰...',
    status: 'published',
    image_url: '/images/art_001.jpg'
});

CREATE (a2:Artifact {
    id: 2,
    name: '唐三彩骆驼载乐俑',
    name_en: 'Glazed Pottery Camel with Musicians',
    category: '陶器',
    material: '陶',
    era_detail: '唐代',
    height_cm: 58.4,
    description: '骆驼昂首屹立，背上驮载...',
    status: 'pending',
    image_url: '/images/art_002.jpg'
});

CREATE (a3:Artifact {
    id: 3,
    name: '清代粉彩百花图瓶',
    name_en: 'Vase with Flowers',
    category: '瓷器',
    material: '陶瓷',
    era_detail: '乾隆年间',
    height_cm: 35.0,
    status: 'published',
    image_url: '/images/art_003.jpg'
});

CREATE (a4:Artifact {
    id: 4,
    name: '宋代汝窑天青釉碗',
    name_en: 'Ru Ware Bowl',
    category: '瓷器',
    material: '瓷',
    era_detail: '宋代',
    height_cm: 6.7,
    diameter_cm: 16.9,
    status: 'published',
    image_url: '/images/art_004.jpg'
});

CREATE (a5:Artifact {
    id: 5,
    name: '明代文徵明《真赏斋图》卷',
    name_en: 'The Zhenshang Studio',
    category: '书画',
    material: '纸本设色',
    era_detail: '明代',
    description: '文徵明晚年代表作...',
    status: 'published',
    image_url: '/images/art_005.jpg'
});

// ============================================================
// 第四部分：创建关系
// ============================================================

// ---- 收藏于 ----
MATCH (a:Artifact {id: 1}), (m:Museum {id: 1})
CREATE (a)-[:COLLECTED_AT]->(m);

MATCH (a:Artifact {id: 2}), (m:Museum {id: 2})
CREATE (a)-[:COLLECTED_AT]->(m);

MATCH (a:Artifact {id: 3}), (m:Museum {id: 3})
CREATE (a)-[:COLLECTED_AT]->(m);

MATCH (a:Artifact {id: 4}), (m:Museum {id: 4})
CREATE (a)-[:COLLECTED_AT]->(m);

MATCH (a:Artifact {id: 5}), (m:Museum {id: 2})
CREATE (a)-[:COLLECTED_AT]->(m);

// ---- 属于朝代 ----
MATCH (a:Artifact {id: 1}), (d:Dynasty {id: 4})
CREATE (a)-[:BELONGS_TO_DYNASTY]->(d);

MATCH (a:Artifact {id: 2}), (d:Dynasty {id: 1})
CREATE (a)-[:BELONGS_TO_DYNASTY]->(d);

MATCH (a:Artifact {id: 3}), (d:Dynasty {id: 5})
CREATE (a)-[:BELONGS_TO_DYNASTY]->(d);

MATCH (a:Artifact {id: 4}), (d:Dynasty {id: 2})
CREATE (a)-[:BELONGS_TO_DYNASTY]->(d);

MATCH (a:Artifact {id: 5}), (d:Dynasty {id: 4})
CREATE (a)-[:BELONGS_TO_DYNASTY]->(d);

// ---- 类型为 ----
MATCH (a:Artifact {id: 1}), (c:Category {name: '瓷器'}) CREATE (a)-[:CATEGORIZED_AS]->(c);
MATCH (a:Artifact {id: 2}), (c:Category {name: '陶器'}) CREATE (a)-[:CATEGORIZED_AS]->(c);
MATCH (a:Artifact {id: 3}), (c:Category {name: '瓷器'}) CREATE (a)-[:CATEGORIZED_AS]->(c);
MATCH (a:Artifact {id: 4}), (c:Category {name: '瓷器'}) CREATE (a)-[:CATEGORIZED_AS]->(c);
MATCH (a:Artifact {id: 5}), (c:Category {name: '书画'}) CREATE (a)-[:CATEGORIZED_AS]->(c);

// ---- 材质为 ----
MATCH (a:Artifact {id: 1}), (m:Material {name: '陶瓷'}) CREATE (a)-[:MADE_OF]->(m);
MATCH (a:Artifact {id: 2}), (m:Material {name: '陶'}) CREATE (a)-[:MADE_OF]->(m);
MATCH (a:Artifact {id: 3}), (m:Material {name: '陶瓷'}) CREATE (a)-[:MADE_OF]->(m);
MATCH (a:Artifact {id: 4}), (m:Material {name: '瓷'}) CREATE (a)-[:MADE_OF]->(m);
MATCH (a:Artifact {id: 5}), (m:Material {name: '纸本设色'}) CREATE (a)-[:MADE_OF]->(m);

// ---- 创作于(艺术家) ----
MATCH (a:Artifact {id: 5}), (ar:Artist {id: 1})
CREATE (a)-[:CREATED_BY]->(ar);

// ============================================================
// 第五部分：验证查询
// ============================================================

// 验证一：查看所有文物及其收藏博物馆和朝代
// MATCH (a:Artifact)-[:COLLECTED_AT]->(m:Museum),
//       (a)-[:BELONGS_TO_DYNASTY]->(d:Dynasty)
// RETURN a.name AS 文物, m.name AS 博物馆, d.name AS 朝代
// ORDER BY d.start_year

// 验证二：查询某朝代的所有瓷器
// MATCH (a:Artifact)-[:CATEGORIZED_AS]->(c:Category {name: '瓷器'}),
//       (a)-[:BELONGS_TO_DYNASTY]->(d:Dynasty {name: '明代'})
// RETURN a.name AS 明代瓷器

// 验证三：查询某位艺术家的全部作品
// MATCH (ar:Artist {name: '文徵明'})<-[:CREATED_BY]-(a:Artifact)
// RETURN a.name AS 文徵明作品

// 验证四：查看与某文物关联的全部实体
// MATCH (a:Artifact {name: '明嘉靖五彩鱼藻纹盖罐'})-[r]->(n)
// RETURN a.name AS 文物, type(r) AS 关系, labels(n) AS 实体类型, n.name AS 关联实体
