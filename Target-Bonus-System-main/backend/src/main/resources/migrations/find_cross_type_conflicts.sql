-- Read-only: lists employees already recorded as BOTH labour and non-labour
-- on the same work date with an overlapping shift (DN overlaps D/N/DN).
-- This does NOT delete or modify anything — for manual review/cleanup only.
SELECT
    m.emp_no,
    m.date_worked,
    m.shift            AS labour_shift,
    m.shift_letter     AS labour_shift_letter,
    m.vessel_no        AS labour_vessel_no,
    m.id               AS labour_entry_id,
    n.shift            AS non_labour_shift,
    n.vessel_no        AS non_labour_vessel_no,
    n.id               AS non_labour_entry_id
FROM manpower_entries m
JOIN non_labour_entries n
  ON n.emp_no = m.emp_no
 AND n.work_date = m.date_worked
 AND (
        n.shift = m.shift
     OR n.shift = 'DN'
     OR m.shift = 'DN'
     )
ORDER BY m.emp_no, m.date_worked;
