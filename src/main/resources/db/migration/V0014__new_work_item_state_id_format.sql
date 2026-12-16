
update domain_event as events
set state_id = concat(view.board_id, '-', view.work_item_id)
from work_item_view AS view
where events.state_id = view.state_id
