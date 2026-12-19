-- Chỉ đọc. Không trả về email, mã người dùng, tên sách hay vị trí đọc.
select
  (select count(*) from public.reading_progress) as progress_count,
  (select count(*) from public.reading_progress
    where chapter < 0 or ratio not between 0 and 1
       or jsonb_typeof(read_chapters) <> 'array') as invalid_rows,
  (select relrowsecurity from pg_class
    where oid = 'public.reading_progress'::regclass) as rls,
  (select pg_get_constraintdef(oid) from pg_constraint
    where conrelid = 'public.reading_progress'::regclass and contype = 'p') as primary_key,
  (select json_agg(json_build_array(roles,cmd,qual,with_check)) from pg_policies
    where schemaname = 'public' and tablename = 'reading_progress') as policies,
  (select json_object_agg(role_name, json_build_object(
    'usage', has_schema_privilege(role_name,'public','USAGE'),
    'select', has_table_privilege(role_name,'public.reading_progress','SELECT'),
    'insert', has_table_privilege(role_name,'public.reading_progress','INSERT'),
    'update', has_table_privilege(role_name,'public.reading_progress','UPDATE'),
    'delete', has_table_privilege(role_name,'public.reading_progress','DELETE')))
   from (values ('authenticated'::name),('anon'::name)) roles(role_name)) as permissions;
