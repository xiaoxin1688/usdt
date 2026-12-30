-- Enable Spanish and Portuguese in the H5 language selector.
-- Safe to run repeatedly: existing rows are updated and missing rows are inserted.

START TRANSACTION;

UPDATE sys_dict_data
SET status = '0',
    dict_label = CASE dict_value
      WHEN 'es' THEN '西班牙语'
      WHEN 'pt' THEN '葡萄牙语'
    END,
    css_class = dict_value,
    list_class = 'success',
    is_default = 'N',
    remark = CASE dict_value
      WHEN 'es' THEN 'español'
      WHEN 'pt' THEN 'Português'
    END,
    update_by = 'migration',
    update_time = NOW()
WHERE dict_type = 't_app_language'
  AND dict_value IN ('es', 'pt');

INSERT INTO sys_dict_data
  (dict_code, dict_sort, dict_label, dict_value, dict_type, css_class,
   list_class, is_default, img_url, status, create_by, create_time,
   update_by, update_time, remark)
SELECT language_data.dict_code,
       language_data.dict_sort,
       language_data.dict_label,
       language_data.dict_value,
       't_app_language',
       language_data.css_class,
       'success',
       'N',
       NULL,
       '0',
       'migration',
       NOW(),
       'migration',
       NOW(),
       language_data.remark
FROM (
  SELECT 608 AS dict_code, 8 AS dict_sort, '西班牙语' AS dict_label,
         'es' AS dict_value, 'es' AS css_class, 'español' AS remark
  UNION ALL
  SELECT 604, 4, '葡萄牙语', 'pt', 'pt', 'Português'
) AS language_data
WHERE NOT EXISTS (
  SELECT 1
  FROM sys_dict_data existing
  WHERE existing.dict_type = 't_app_language'
    AND existing.dict_value = language_data.dict_value
);

COMMIT;

-- Verify both entries are enabled and unique in the language dictionary.
SELECT dict_code, dict_value, status
FROM sys_dict_data
WHERE dict_type = 't_app_language'
  AND dict_value IN ('es', 'pt');
